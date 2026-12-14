package bunsik.server.game;

import bunsik.common.CustomerType;
import bunsik.common.DifficultyConfig;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreInfo;
import java.util.List;

/** 단계별 난이도, 손님 유형 추첨, STORE_INFO 형식 검사 */
public final class DifficultyTest {
    public static void main(String[] args) {
        testStageBoundaries();
        testScheduleByStage();
        testSameSeedSameStores();
        testStoreInfoRoundTrip();
        System.out.println("DifficultyTest: PASS");
    }

    // 0초, 60초, 120초 경계에서 단계 상승
    private static void testStageBoundaries() {
        check(DifficultyConfig.stageAt(0) == 1 && DifficultyConfig.stageAt(59_999) == 1, "stage 1 before 60s");
        check(DifficultyConfig.stageAt(60_000) == 2 && DifficultyConfig.stageAt(119_999) == 2, "stage 2 from 60s");
        check(DifficultyConfig.stageAt(120_000) == 3 && DifficultyConfig.stageAt(180_000) == 3, "stage 3 from 120s");
    }

    // 단계별 메뉴 수, VIP 여부, 손님 간격 범위
    private static void testScheduleByStage() {
        CustomerSchedule schedule = new CustomerSchedule(7);
        boolean vipInStage3 = false;
        int relaxedInStage1 = 0;
        int normalInStage3 = 0;
        for (int i = 0; i < 1000; i++) {
            CustomerSchedule.Draw first = schedule.next(1);
            check(first.menu().ordinal() < 3 && first.type() != CustomerType.VIP, "stage 1: three menus, no VIP");
            check(first.gap() >= 6_000 && first.gap() <= 9_000, "stage 1 gap");
            if (first.type() == CustomerType.RELAXED) relaxedInStage1++;
            CustomerSchedule.Draw third = schedule.next(3);
            check(third.gap() >= 3_000 && third.gap() <= 5_000, "stage 3 gap");
            vipInStage3 |= third.type() == CustomerType.VIP;
            if (third.type() == CustomerType.NORMAL) normalInStage3++;
        }
        check(vipInStage3, "stage 3 draws VIP customers");
        // 느긋한 손님 약 10%, 3단계에서도 일반 손님이 약 65% 이상
        check(relaxedInStage1 > 60 && relaxedInStage1 < 140, "stage 1 relaxed about 10%: " + relaxedInStage1);
        check(normalInStage3 > 600, "stage 3 normal at least about 65%: " + normalInStage3);
    }

    // 같은 seed의 두 식당은 3분 동안 같은 손님, 같은 단계, 같은 VIP 배치
    private static void testSameSeedSameStores() {
        Store a = new Store(99);
        Store b = new Store(99);
        a.begin(0);
        b.begin(0);
        boolean stageToast = false;
        for (long now = 100; now <= 180_000; now += 100) {
            a.update(now);
            b.update(now);
            for (Message e : a.drainEvents()) {
                stageToast |= e.type() == MessageType.TOAST && e.get(0).startsWith("2단계");
            }
            b.drainEvents();
            check(a.storeInfo(0).equals(b.storeInfo(0)), "same STORE_INFO at " + now);
            check(a.snapshot(0, now).equals(b.snapshot(0, now)), "same STATE at " + now);
        }
        check(a.stage() == 3 && stageToast, "stage rises with a notice");
    }

    // STORE_INFO 인코딩, 해석 왕복과 빈 대기줄 표기
    private static void testStoreInfoRoundTrip() {
        var n = CustomerType.NORMAL;
        StoreInfo info = new StoreInfo(1, 2, List.of(n, CustomerType.VIP, CustomerType.RELAXED, n),
                List.of(CustomerType.VIP), 0, 0, 0, 3);
        String line = info.toMessage().encode();
        check(line.equals("STORE_INFO|1|2|0,1,2,0|1|0|0|0|3"), "STORE_INFO format: " + line);
        check(StoreInfo.fromMessage(Message.parse(line)).equals(info), "STORE_INFO round trip");
        StoreInfo empty = new StoreInfo(0, 1, List.of(n, n, n, n), List.of(), 0, 0, 0, 0);
        check(empty.toMessage().encode().equals("STORE_INFO|0|1|0,0,0,0|-|0|0|0|0"), "empty queue is -");
        try {
            StoreInfo.fromMessage(Message.parse("STORE_INFO|0|1|0,3|-|0|0|0|0"));
            throw new AssertionError("invalid flag accepted");
        } catch (IllegalArgumentException expected) {
        }
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
