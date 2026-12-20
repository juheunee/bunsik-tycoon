package bunsik.server.game;

import bunsik.common.GameConfig;
import bunsik.common.Menu;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot.Hand;
import bunsik.common.TableState;
import java.util.List;

public final class StoreKitchenTest {
    public static void main(String[] args) {
        testPickupAcrossEachStation();
        testCookingAndServing();
        testDiscardAtMovedTarget();
        testMixedHandsAtDishBin();
        testServeHandChoice();
        System.out.println("StoreKitchenTest: PASS");
    }

    // 각 메뉴의 조리대에서 조리한 음식을 집을 수 있는지 확인한다.
    private static void testPickupAcrossEachStation() {
        for (var station : StoreLayout.COOK_STATIONS) {
            Store store = new Store(42);
            store.begin(0);
            var bounds = station.bounds();
            var stand = station.position();
            // 조리대 칸 안쪽 좌표를 보내도 벽 앞에서 멈추고 같은 메뉴로 조리
            store.handle(new Message(MessageType.MOVE, stand.x(), stand.y(), false), 0);
            store.handle(new Message(MessageType.MOVE, bounds.x() + 20, stand.y(), false), 0);
            store.handle(new Message(MessageType.COOK, station.menu()), 0);
            check(store.snapshot(0, 0).stations().containsKey(station.menu()), station.menu() + " cooks at the wall");
            long readyAt = station.menu().cookTimeMs;
            store.update(readyAt);
            store.handle(new Message(MessageType.INTERACT, stand.x(),
                    bounds.y() + bounds.height() - 1 - StoreLayout.CHEF_FOOT_OFFSET_Y), readyAt);
            check(store.snapshot(0, readyAt).hands().getFirst().menu() == station.menu(),
                    station.menu() + " pickup works at the bottom edge of the wall");
        }
    }

    private static void testCookingAndServing() {
        Store store = new Store(1); // 단계별 손님 간격에서 42초까지 서로 다른 두 주문과 대기줄 2명이 나오는 seed
        store.begin(0);
        long now = 42000;
        for (long tick = 1000; tick <= now; tick += 1000) store.update(tick);
        Menu first = store.orderedMenu(0);
        Menu second = store.orderedMenu(1);
        check(first != second && store.queueSize() >= 2, "seed provides different orders and a waiting line");
        interact(store, StoreLayout.TABLES.get(0), now);
        interact(store, StoreLayout.TABLES.get(1), now);
        cook(store, first, now);
        cook(store, first, now + 10);
        cook(store, second, now + 20);
        var cooking = store.snapshot(0, now + 20).stations();
        check(cooking.get(first) == first.cookTimeMs - 20 && cooking.get(second) == second.cookTimeMs,
                "duplicate does not restart the first timer, second menu cooks independently");

        now += Math.max(first.cookTimeMs, second.cookTimeMs) + 20;
        store.update(now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.EMPTY, Hand.EMPTY)), "cooking does not fill hands");
        cook(store, first, now);
        check(store.snapshot(0, now).stations().get(first) == 0, "ready food occupies the station");
        interact(store, station(first), now);
        interact(store, station(second), now);
        check(store.snapshot(0, now).hands().equals(List.of(new Hand(first, false), new Hand(second, false))),
                "two independent pickups");

        interact(store, StoreLayout.TABLES.get(1), now);
        check(store.snapshot(0, now).hands().equals(List.of(new Hand(first, false), Hand.EMPTY)),
                "orders select the matching hand");
        interact(store, StoreLayout.TABLES.get(0), now);
        check(store.served() == 2, "both meals served");
        now += GameConfig.EAT_MS;
        store.update(now);
        check(store.tableState(0) == TableState.DIRTY && store.tableState(1) == TableState.DIRTY,
                "customers cannot sit at dirty tables");
        interact(store, StoreLayout.TABLES.get(0), now);
        interact(store, StoreLayout.TABLES.get(1), now);
        check(store.tableState(0) == TableState.WAITING_ORDER && store.tableState(1) == TableState.WAITING_ORDER,
                "waiting customers can sit immediately after lifting dishes");
        check(store.gold() >= first.price + second.price, "cleaning pays each table");
        check(store.snapshot(0, now).hands().equals(List.of(Hand.DISH, Hand.DISH)), "both hands carry dishes");

        cook(store, first, now);
        now += first.cookTimeMs;
        store.update(now);
        interact(store, station(first), now);
        check(store.snapshot(0, now).stations().get(first) == 0, "full hands leave ready food on the station");
        interact(store, StoreLayout.DISH_BIN_INTERACT, now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.EMPTY, Hand.EMPTY)), "dish bin empties both hands");
    }

    private static void testMixedHandsAtDishBin() {
        Store store = new Store(42);
        store.begin(0);
        long now = GameConfig.ARRIVAL_GAP_MIN_MS;
        store.update(now);
        Menu order = store.orderedMenu(0);
        Menu extra = order == Menu.GIMBAP ? Menu.SUNDAE : Menu.GIMBAP;
        interact(store, StoreLayout.TABLES.getFirst(), now);
        cook(store, order, now);
        cook(store, extra, now);
        now += Math.max(order.cookTimeMs, extra.cookTimeMs);
        store.update(now);
        interact(store, station(order), now);
        interact(store, station(extra), now);
        interact(store, StoreLayout.TABLES.getFirst(), now);
        now += GameConfig.EAT_MS;
        store.update(now);
        interact(store, StoreLayout.TABLES.getFirst(), now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.DISH, new Hand(extra, false))), "mixed carry");
        interact(store, new StoreLayout.Position(610, 429), now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.DISH, new Hand(extra, false))),
                "position outside both bin targets is not interactive");
        interact(store, StoreLayout.DISH_BIN_INTERACT, now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.EMPTY, new Hand(extra, false))),
                "dish bin leaves food in the same hand");
    }

    private static void testDiscardAtMovedTarget() {
        Store store = new Store(42);
        store.begin(0);
        long now = GameConfig.ARRIVAL_GAP_MIN_MS;
        store.update(now);
        Menu order = store.orderedMenu(0);
        interact(store, StoreLayout.TABLES.getFirst(), now);
        cook(store, order, now);
        now += order.cookTimeMs;
        store.update(now);
        interact(store, station(order), now);
        check(store.snapshot(0, now).hands().get(0).menu() == order, "food picked up before discard");

        interact(store, new StoreLayout.Position(600, 350), now);
        check(store.snapshot(0, now).hands().get(0).menu() == order,
                "old discard position is no longer interactive");
        interact(store, StoreLayout.DISCARD, now);
        check(store.snapshot(0, now).hands().equals(List.of(Hand.EMPTY, Hand.EMPTY)),
                "discard works at the moved position");
    }

    // 주문 메뉴를 양손에 들면 INTERACT는 손 선택 요청만, SERVE|손으로 고른 손만 서빙
    private static void testServeHandChoice() {
        Store store = new Store(42);
        store.begin(0);
        long now = GameConfig.ARRIVAL_GAP_MIN_MS;
        store.update(now);
        Menu order = store.orderedMenu(0);
        var table = StoreLayout.TABLES.getFirst();
        interact(store, table, now);
        for (int i = 0; i < 2; i++) {
            cook(store, order, now);
            now += order.cookTimeMs;
            store.update(now);
            interact(store, station(order), now);
        }
        check(store.snapshot(0, now).hands().equals(List.of(new Hand(order, false), new Hand(order, false))),
                "same menu in both hands");
        store.drainEvents();

        interact(store, table, now);
        check(store.served() == 0 && lastToast(store).contains("서빙할 손을 골라"), "both hands match: ask which hand");
        store.handle(new Message(MessageType.MOVE, StoreLayout.SPAWN.x(), StoreLayout.SPAWN.y(), false), now);
        store.handle(new Message(MessageType.SERVE, 1), now);
        check(store.served() == 0 && lastToast(store).contains("테이블 앞에서만"), "SERVE away from the table");
        store.handle(new Message(MessageType.MOVE, table.x(), table.y(), false), now);
        try {
            store.handle(new Message(MessageType.SERVE, 2), now);
            throw new AssertionError("invalid hand accepted");
        } catch (IllegalArgumentException expected) {
        }
        store.handle(new Message(MessageType.SERVE, 1), now);
        check(store.served() == 1 && store.tableState(0) == TableState.EATING
                && store.snapshot(0, now).hands().equals(List.of(new Hand(order, false), Hand.EMPTY)),
                "SERVE|1 serves only the right hand");
        store.handle(new Message(MessageType.SERVE, 0), now);
        check(store.served() == 1 && lastToast(store).contains("테이블 앞에서만"), "no second serve to an eating table");
    }

    private static String lastToast(Store store) {
        List<Message> toasts = store.drainEvents().stream()
                .filter(m -> m.type() == MessageType.TOAST).toList();
        return toasts.isEmpty() ? "" : toasts.getLast().get(0);
    }

    private static void cook(Store store, Menu menu, long now) {
        var point = station(menu);
        store.handle(new Message(MessageType.MOVE, point.x(), point.y(), false), now);
        store.handle(new Message(MessageType.COOK, menu), now);
    }

    private static StoreLayout.Position station(Menu menu) {
        return StoreLayout.COOK_STATIONS.stream().filter(station -> station.menu() == menu)
                .findFirst().orElseThrow().position();
    }

    private static void interact(Store store, StoreLayout.Position point, long now) {
        store.handle(new Message(MessageType.INTERACT, point.x(), point.y()), now);
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
