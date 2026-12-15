package bunsik.client.render;

import bunsik.common.StoreLayout;
import bunsik.common.Menu;
import bunsik.common.StoreSnapshot;
import bunsik.common.TableState;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Snapshot-driven movement, frame rendering, classpath resources and vector fallback. */
public final class GameResourceTest {
    public static void main(String[] args) {
        boolean missing = args.length > 0 && "--missing".equals(args[0]);
        check(Sprites.image("/sprites/customer-step-0.png").isEmpty() == missing,
                "first walking frame in expected classpath state");
        check(Sprites.image("/sprites/customer-step-1.png").isEmpty() == missing,
                "second walking frame in expected classpath state");
        for(String name:new String[]{"chef-pixel.png","table-pixel.png","chair-pixel.png",
                "customer-3-1.png","customer-legs-0.png","sink-pixel-wide.png","trash-pixel.png"})
            check(Sprites.image("/sprites/"+name).isEmpty()==missing,
                    "pixel sprite in expected classpath state: "+name);
        check(Sprites.image("/sprites/absent.png").isEmpty(), "missing image is safe");
        for (Menu menu : Menu.values()) {
            for (String use : List.of("station","menu","icon","hand","serving")) {
                var path = "/food/"+use+"/"+menu.name().toLowerCase(Locale.ROOT)+".png";
                var art = Sprites.image(path);
                check(missing ? art.isEmpty() : art.isPresent() && art.get().getColorModel().hasAlpha()
                        && (art.get().getRGB(0,0) >>> 24)==0, "transparent artwork: "+path);
            }
            var food = Sprites.image("/food/" + menu.name().toLowerCase(Locale.ROOT) + ".png");
            check(missing ? food.isEmpty() : food.isPresent() && food.get().getColorModel().hasAlpha()
                    && food.get().getWidth() > 0 && food.get().getHeight() > 0,
                    "transparent food image in classpath: " + menu);
        }

        CustomerWalkAnimator animator = new CustomerWalkAnimator();
        StoreSnapshot empty = StoreSnapshot.empty();
        animator.observe(empty, 0);
        StoreSnapshot queued = with(empty, empty.tables(), List.of(new StoreSnapshot.CustomerView(900, 3)));
        animator.observe(queued, 100);
        var arrival = animator.visible(100).getFirst();
        check(arrival.destination() == CustomerWalkAnimator.Destination.QUEUE
                && arrival.x() == StoreLayout.CUSTOMER_ENTRY.x()
                && arrival.y() == StoreLayout.CUSTOMER_ENTRY.y(), "arrival starts at entrance");
        check(animator.visible(300).getFirst().y() < arrival.y(), "arrival moves toward queue");
        check(animator.visible(2000).isEmpty(), "arrival completes at server position");

        var tables = new ArrayList<>(empty.tables());
        tables.set(0, new StoreSnapshot.TableView(TableState.WAITING_ORDER, null, 850, 0, 3));
        StoreSnapshot seated = with(queued, tables, List.of());
        animator.observe(seated, 2100);
        var seating = animator.visible(2100).getFirst();
        check(seating.destination() == CustomerWalkAnimator.Destination.TABLE
                && seating.x() == StoreLayout.QUEUE.getFirst().x()
                && seating.y() == StoreLayout.QUEUE.getFirst().y(), "seating starts at queue position");
        check(animator.visible(2400).getFirst().x() > seating.x(), "customer walks to table");
        check(animator.visible(4000).isEmpty(), "seating finishes without changing STATE");
        check(seated.tables().getFirst().state() == TableState.WAITING_ORDER,
                "visual animation does not change server state");

        var expandedTables = new ArrayList<>(empty.tables());
        expandedTables.add(new StoreSnapshot.TableView(TableState.EMPTY, null, -1, 0, 0));
        StoreSnapshot expanded = with(empty, expandedTables, List.of());
        CustomerWalkAnimator expandedAnimator = new CustomerWalkAnimator();
        expandedAnimator.observe(expanded, 0);
        expandedTables.set(4, new StoreSnapshot.TableView(TableState.WAITING_ORDER, null, 900, 0, 5));
        StoreSnapshot fifthTable = with(expanded, expandedTables, List.of());
        expandedAnimator.observe(fifthTable, 100);
        check(expandedAnimator.visible(100).getFirst().index() == 4,
                "B7 fifth table uses its current table destination");

        BufferedImage first = renderCustomer(0);
        BufferedImage second = renderCustomer(1);
        if (!missing) check(different(first, second), "walking frames have visible leg changes");
        BufferedImage store = new BufferedImage(640, 480, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = store.createGraphics();
        StoreRenderer.paint(g, seated, seated.chefX(), seated.chefY(), false,
                null, "", animator, 2400);
        StoreRenderer.paint(g, fifthTable, fifthTable.chefX(), fifthTable.chefY(), false,
                null, "", expandedAnimator, 300);
        g.dispose();
        check(store.getRGB(230, 210) != 0, "store renders while customer is walking");
        System.out.println("GameResourceTest: PASS (" + (missing ? "missing fallback" : "images and animation") + ")");
    }

    private static StoreSnapshot with(StoreSnapshot previous, List<StoreSnapshot.TableView> tables,
            List<StoreSnapshot.CustomerView> queue) {
        return new StoreSnapshot(previous.slot(), previous.timeLeftMs() - 100,
                previous.gold(), previous.servedCustomers(), previous.sales(), previous.satisfaction(),
                previous.chefX(), previous.chefY(), previous.facingLeft(), previous.hands(),
                previous.stations(), tables, queue);
    }

    private static BufferedImage renderCustomer(int frame) {
        BufferedImage image = new BufferedImage(100, 100, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Sprites.customer(g, 50, 65, 900, 3, frame);
        g.dispose();
        return image;
    }

    private static boolean different(BufferedImage a, BufferedImage b) {
        for (int y = 0; y < a.getHeight(); y++) {
            for (int x = 0; x < a.getWidth(); x++) {
                if (a.getRGB(x, y) != b.getRGB(x, y)) return true;
            }
        }
        return false;
    }

    private static void check(boolean valid, String reason) {
        if (!valid) throw new AssertionError(reason);
    }
}
