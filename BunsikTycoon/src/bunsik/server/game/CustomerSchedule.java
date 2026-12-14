package bunsik.server.game;

import bunsik.common.CustomerType;
import bunsik.common.DifficultyConfig;
import bunsik.common.Menu;

import java.util.Random;

/** 손님 등장 순서, 메뉴, 간격 (같은 seed → 같은 손님 명단) */
final class CustomerSchedule {

    /** 손님 한 명의 추첨 결과 */
    record Draw(Menu menu, int look, CustomerType type, long gap) {
    }

    private static final int LOOK_COUNT = 24;
    private final Random random;

    CustomerSchedule(long seed) {
        this.random = new Random(seed);
    }

    /** 단계에 맞는 손님 추첨 (두 식당 명단 일치를 위해 항상 메뉴 → 생김새 → 유형 → 간격 순서) */
    Draw next(int stage) {
        Menu menu = Menu.values()[random.nextInt(DifficultyConfig.menuCount(stage))];
        int look = random.nextInt(LOOK_COUNT);
        // 유형은 한 번의 추첨으로 VIP, 느긋한 손님, 일반 순서로 구간을 나눔 (둘이 겹치지 않음)
        int roll = random.nextInt(100);
        int vip = DifficultyConfig.vipPercent(stage);
        CustomerType type = roll < vip ? CustomerType.VIP
                : roll < vip + DifficultyConfig.RELAXED_PERCENT ? CustomerType.RELAXED
                : CustomerType.NORMAL;
        int min = DifficultyConfig.gapMinMs(stage);
        long gap = min + random.nextInt(DifficultyConfig.gapMaxMs(stage) - min + 1);
        return new Draw(menu, look, type, gap);
    }
}
