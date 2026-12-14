package bunsik.server.game;

import bunsik.common.CustomerType;
import bunsik.common.EffectType;
import bunsik.common.GameConfig;
import bunsik.common.Menu;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreLayout;
import java.lang.reflect.Field;
import java.util.List;

/** 식사 값(손님 유형, 콤보 팁), 콤보 유지와 끊김, 폐기 벌점 검사 */
public final class ComboPenaltyTest {
    public static void main(String[] args) throws Exception {
        testMealGold();
        testComboChainAndExpiry();
        testDiscardPenalty();
        System.out.println("ComboPenaltyTest: PASS");
    }

    // 떡볶이 30G, 인내심 100%에서 서빙: 일반 30+15, VIP 60+30, 느긋한 손님 팁 절반, 콤보 팁 최대 +50%
    private static void testMealGold() {
        check(meal(CustomerType.NORMAL, 1) == 45, "normal meal");
        check(meal(CustomerType.VIP, 1) == 90, "VIP meal doubles price and tip");
        check(meal(CustomerType.RELAXED, 1) == 38, "relaxed customer tips half");
        check(meal(CustomerType.NORMAL, 3) == 48, "3 combo adds 20% tip");
        check(meal(CustomerType.NORMAL, 10) == 53, "combo tip capped at 50%");
    }

    private static int meal(CustomerType type, int combo) {
        Customer c = new Customer(1, Menu.TTEOKBOKKI, 0, 0, type, GameConfig.PATIENCE_MS);
        c.served = true;
        c.patienceAtServe = 1.0;
        c.comboAtServe = combo;
        return Store.mealGold(c);
    }

    // 두 손님을 20초 안에 연달아 서빙하면 2콤보, 마지막 서빙 후 20초가 지나면 끊김
    private static void testComboChainAndExpiry() {
        Store store = new Store(42);
        store.begin(0);
        long now = GameConfig.ARRIVAL_GAP_MIN_MS;
        store.update(now);
        now = serve(store, 0, now);
        check(store.combo() == 1, "first serve starts combo");
        while (store.orderedMenu(1) == null) {
            now += 100;
            store.update(now);
        }
        now = serve(store, 1, now);
        check(store.combo() == 2, "second serve within window continues combo");
        check(store.drainEvents().stream().anyMatch(m -> m.type() == MessageType.EFFECT
                && m.get(0).equals(EffectType.COMBO.name()) && m.getInt(1) == 2), "COMBO effect sent");
        store.update(now + GameConfig.COMBO_WINDOW_MS + 100);
        check(store.combo() == 0, "combo expires after window");
    }

    // 주문 받기, 조리, 집기, 서빙 순서로 처리하고 처리 후 시각 반환
    private static long serve(Store store, int table, long now) {
        var point = StoreLayout.TABLES.get(table);
        interact(store, point, now);
        Menu order = store.orderedMenu(table);
        cook(store, order, now);
        now += order.cookTimeMs;
        store.update(now);
        interact(store, station(order), now);
        interact(store, point, now);
        return now;
    }

    // 떡볶이 벌점 9G (30%), 골드가 부족하면 가진 만큼만, 0이면 벌점 없음
    private static void testDiscardPenalty() throws Exception {
        Store store = new Store(42);
        store.begin(0);
        long now = GameConfig.ARRIVAL_GAP_MIN_MS;
        store.update(now);
        interact(store, StoreLayout.TABLES.getFirst(), now);
        Menu order = store.orderedMenu(0);
        int penalty = (int) Math.round(order.price * GameConfig.DISCARD_PENALTY_RATE);

        now = holdFood(store, order, now);
        setGold(store, 100);
        store.drainEvents();
        interact(store, StoreLayout.DISCARD, now);
        check(store.gold() == 100 - penalty, "discard costs 30% of price");
        check(penaltyEffect(store) == penalty, "PENALTY effect carries the amount");

        now = holdFood(store, order, now);
        setGold(store, 0);
        store.drainEvents();
        interact(store, StoreLayout.DISCARD, now);
        check(store.gold() == 0 && penaltyEffect(store) == 0, "gold never goes below zero");
    }

    private static long holdFood(Store store, Menu menu, long now) {
        cook(store, menu, now);
        now += menu.cookTimeMs;
        store.update(now);
        interact(store, station(menu), now);
        return now;
    }

    private static int penaltyEffect(Store store) {
        List<Message> effects = store.drainEvents().stream().filter(m -> m.type() == MessageType.EFFECT
                && m.get(0).equals(EffectType.PENALTY.name())).toList();
        check(effects.size() == 1, "one PENALTY effect");
        return effects.getFirst().getInt(1);
    }

    private static void setGold(Store store, int gold) throws Exception {
        Field field = Store.class.getDeclaredField("gold");
        field.setAccessible(true);
        field.setInt(store, gold);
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
