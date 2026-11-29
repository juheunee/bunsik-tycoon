package bunsik.common;

/** 골드 상점 강화 종류와 단계별 가격 (BUY|종류 이름) */
public enum UpgradeType {

    MOVE_SPEED("이동 속도", new int[]{40, 80, 120}),
    COOK_SPEED("요리 속도", new int[]{50, 100, 150}),
    TABLE("테이블 추가", new int[]{80, 160});

    /** 이동, 요리 속도의 단계당 효과 (15%) */
    public static final double STEP = 0.15;

    public final String label;
    private final int[] prices;

    UpgradeType(String label, int[] prices) {
        this.label = label;
        this.prices = prices;
    }

    public int maxLevel() {
        return prices.length;
    }

    /** 현재 단계에서 다음 단계로 올리는 가격 */
    public int priceFor(int currentLevel) {
        return prices[currentLevel];
    }

    /** 이동 속도 배율 (클라이언트 이동과 서버 검증 공통) */
    public static double moveSpeedRate(int level) {
        return 1 + STEP * level;
    }

    /** 조리 시간 배율 */
    public static double cookTimeRate(int level) {
        return 1 - STEP * level;
    }
}
