package bunsik.server.game;

import bunsik.common.Menu;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreLayout;
import bunsik.common.UpgradeType;
import java.lang.reflect.Field;
import java.util.List;

/** 골드 상점 구매 검증, 강화 효과, 열린 테이블 수 검사 */
public final class UpgradeTest {
    public static void main(String[] args) throws Exception {
        testGoldAndMaxLevel();
        testExtraTables();
        testCookSpeed();
        testInvalidRequest();
        System.out.println("UpgradeTest: PASS");
    }

    // 골드 부족 거부, 구매 시 골드 차감과 단계 상승, 최고 단계 이후 거부
    private static void testGoldAndMaxLevel() throws Exception {
        Store store = started();
        buy(store, UpgradeType.MOVE_SPEED);
        check(store.level(UpgradeType.MOVE_SPEED) == 0 && lastToast(store).contains("골드가 부족해요"), "not enough gold");
        setGold(store, 500);
        buy(store, UpgradeType.MOVE_SPEED);
        check(store.gold() == 460 && store.level(UpgradeType.MOVE_SPEED) == 1, "first purchase costs 40G");
        check(store.storeInfo(0).moveLevel() == 1, "STORE_INFO carries the move level");
        buy(store, UpgradeType.MOVE_SPEED);
        buy(store, UpgradeType.MOVE_SPEED);
        check(store.gold() == 260 && store.level(UpgradeType.MOVE_SPEED) == 3, "80G and 120G for levels 2, 3");
        store.drainEvents();
        buy(store, UpgradeType.MOVE_SPEED);
        check(store.gold() == 260 && lastToast(store).contains("최고 단계"), "no purchase beyond max level");
    }

    // 테이블은 처음 4개, 강화마다 1개씩 최대 6개, 닫힌 테이블은 상호작용과 STATE에서 제외
    private static void testExtraTables() throws Exception {
        Store store = started();
        check(store.snapshot(0, 0).tables().size() == 4 && store.storeInfo(0).tableTypes().size() == 4, "four tables at start");
        setGold(store, 1000);
        buy(store, UpgradeType.TABLE);
        check(store.snapshot(0, 0).tables().size() == 5 && store.storeInfo(0).tableLevel() == 1, "fifth table opens");
        buy(store, UpgradeType.TABLE);
        check(store.snapshot(0, 0).tables().size() == 6 && store.gold() == 760, "sixth table for 160G");
        buy(store, UpgradeType.TABLE);
        check(store.gold() == 760 && store.snapshot(0, 0).tables().size() == 6, "at most six tables");
        check(bunsik.common.StoreSnapshot.fromMessage(store.snapshot(0, 0).toMessage()).tables().size() == 6, "six-table STATE round trip");
        // 4개는 기본 배치, 5개부터 3열 배치, 모든 테이블이 대기 공간과 주방 사이
        check(StoreLayout.tablesFor(4).equals(StoreLayout.TABLES), "four tables keep the default layout");
        check(StoreLayout.tablesFor(5).equals(StoreLayout.EXPANDED_TABLES.subList(0, 5)), "five tables use the expanded layout");
        check(StoreLayout.EXPANDED_TABLES.stream().allMatch(p -> p.x() - 49 > 100 && p.x() + 49 < 491), "expanded tables between queue and kitchen");
    }

    // 요리 속도 1단계: 떡볶이 4000ms → 3400ms
    private static void testCookSpeed() throws Exception {
        Store store = started();
        setGold(store, 100);
        buy(store, UpgradeType.COOK_SPEED);
        var station = StoreLayout.COOK_STATIONS.stream().filter(s -> s.menu() == Menu.TTEOKBOKKI).findFirst().orElseThrow();
        store.handle(new Message(MessageType.MOVE, station.position().x(), station.position().y(), false), 0);
        store.handle(new Message(MessageType.COOK, Menu.TTEOKBOKKI), 0);
        long remaining = store.snapshot(0, 0).stations().get(Menu.TTEOKBOKKI);
        check(remaining == Math.round(Menu.TTEOKBOKKI.cookTimeMs * 0.85), "cook time shortened: " + remaining);
    }

    // 알 수 없는 강화 종류는 IllegalArgumentException (게임방이 로그만 남기고 무시)
    private static void testInvalidRequest() {
        Store store = started();
        try {
            store.handle(new Message(MessageType.BUY, "ABC"), 0);
            throw new AssertionError("unknown upgrade accepted");
        } catch (IllegalArgumentException expected) {
        }
    }

    private static Store started() {
        Store store = new Store(1);
        store.begin(0);
        return store;
    }

    private static void buy(Store store, UpgradeType type) {
        store.handle(new Message(MessageType.BUY, type.name()), 0);
    }

    private static String lastToast(Store store) {
        List<Message> toasts = store.drainEvents().stream()
                .filter(m -> m.type() == MessageType.TOAST).toList();
        return toasts.isEmpty() ? "" : toasts.getLast().get(0);
    }

    // 손님 서빙 없이 구매를 시험하기 위한 골드 설정
    private static void setGold(Store store, int gold) throws Exception {
        Field field = Store.class.getDeclaredField("gold");
        field.setAccessible(true);
        field.setInt(store, gold);
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
