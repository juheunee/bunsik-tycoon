import bunsik.client.ui.GamePanel;
import bunsik.common.*;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/** Reproducible capture of the real GamePanel at the v2 reference's game state. */
public final class V2Capture {
    public static void main(String[] args) throws Exception {
        var tables = List.of(
                new StoreSnapshot.TableView(TableState.WAITING_FOOD, Menu.TTEOKBOKKI, 730, 0, 0),
                new StoreSnapshot.TableView(TableState.EATING, Menu.GIMBAP, -1, 0, 1),
                new StoreSnapshot.TableView(TableState.DIRTY, null, -1, 41, 2),
                new StoreSnapshot.TableView(TableState.WAITING_ORDER, null, 760, 0, 3));
        var queue = List.of(new StoreSnapshot.CustomerView(850, 4),
                new StoreSnapshot.CustomerView(240, 5));
        var stations = new EnumMap<Menu, Long>(Menu.class);
        stations.put(Menu.TTEOKBOKKI, 0L);
        stations.put(Menu.GIMBAP, Menu.GIMBAP.cookTimeMs / 2L);
        stations.put(Menu.TWIGIM, 0L);
        stations.put(Menu.EOMUK, Menu.EOMUK.cookTimeMs / 2L);
        var state = new StoreSnapshot(0, 128000, 214, 7, 6, 84, 230, 310, false,
                List.of(new StoreSnapshot.Hand(Menu.TTEOKBOKKI, false), StoreSnapshot.Hand.EMPTY),
                stations, tables, queue);
        var panel = new GamePanel(message -> { }, () -> { });
        panel.setSize(1200, 700);
        panel.names("주흔", "상대");
        panel.setState(state);
        panel.setBlocked(false);
        panel.notice("");
        var image = new BufferedImage(1200, 700, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        panel.paint(graphics);
        graphics.dispose();
        ImageIO.write(image, "png", new File(args[0]));
    }
}
