package bunsik.common;

/** 단계별 난이도와 VIP, 느긋한 손님 설정 (게임 시작 후 경과 시간 기준) */
public final class DifficultyConfig {

    private DifficultyConfig() {
    }

    // 단계 시작 시각 (1단계, 2단계, 3단계)
    private static final long[] STAGE_START_MS = {0, 60_000, 120_000};
    // 단계별 등장 메뉴 수 (Menu 앞에서부터)
    private static final int[] MENU_COUNT = {3, 4, 5};
    // 단계별 손님 등장 간격
    private static final int[] GAP_MIN_MS = {6_000, 4_000, 3_000};
    private static final int[] GAP_MAX_MS = {9_000, 7_000, 5_000};
    // 단계별 VIP 등장 확률(%)
    private static final int[] VIP_PERCENT = {0, 15, 25};
    // 느긋한 손님 등장 확률(%), 모든 단계 같음 (VIP와 한 번의 추첨으로 나눠 둘이 겹치지 않음)
    public static final int RELAXED_PERCENT = 10;

    /** VIP 인내심 비율 (일반 손님 대비) */
    public static final double VIP_PATIENCE_RATE = 0.6;
    /** VIP 기본 가격 배수 */
    public static final int VIP_PRICE_MULTIPLIER = 2;
    /** 느긋한 손님 인내심 비율 (일반 손님 대비) */
    public static final double RELAXED_PATIENCE_RATE = 1.5;
    /** 느긋한 손님 팁 비율 (일반 손님 대비) */
    public static final double RELAXED_TIP_RATE = 0.5;

    /** 경과 시간 → 단계 (1부터) */
    public static int stageAt(long elapsedMs) {
        int stage = 1;
        for (int i = 0; i < STAGE_START_MS.length; i++) {
            if (elapsedMs >= STAGE_START_MS[i]) {
                stage = i + 1;
            }
        }
        return stage;
    }

    public static int menuCount(int stage) {
        return MENU_COUNT[stage - 1];
    }

    public static int gapMinMs(int stage) {
        return GAP_MIN_MS[stage - 1];
    }

    public static int gapMaxMs(int stage) {
        return GAP_MAX_MS[stage - 1];
    }

    public static int vipPercent(int stage) {
        return VIP_PERCENT[stage - 1];
    }
}
