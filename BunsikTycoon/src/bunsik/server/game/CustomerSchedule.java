package bunsik.server.game;

import bunsik.common.DifficultyConfig;
import bunsik.common.Menu;

import java.util.Random;

/** 손님 등장 순서, 메뉴, 간격 (같은 seed → 같은 손님 명단) */
final class CustomerSchedule {

    /** 손님 한 명의 추첨 결과 */
    record Draw(Menu menu, int look, boolean vip, long gap) {
    }

    private static final int LOOK_COUNT = 24;
    private final Random random;

    CustomerSchedule(long seed) {
        this.random = new Random(seed);
    }

    /** 단계에 맞는 손님 추첨 (두 식당 명단 일치를 위해 항상 메뉴 → 생김새 → VIP → 간격 순서) */
    Draw next(int stage) {
        Menu menu = Menu.values()[random.nextInt(DifficultyConfig.menuCount(stage))];
        int look = random.nextInt(LOOK_COUNT);
        boolean vip = random.nextInt(100) < DifficultyConfig.vipPercent(stage);
        int min = DifficultyConfig.gapMinMs(stage);
        long gap = min + random.nextInt(DifficultyConfig.gapMaxMs(stage) - min + 1);
        return new Draw(menu, look, vip, gap);
    }
}