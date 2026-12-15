package bunsik.common;

public final class GameConfig {
    private GameConfig() { }
    public static final int GAME_DURATION_MS = 180000;
    public static final int TABLE_COUNT = 4;
    /** 테이블 추가 강화로 늘어날 수 있는 최대 테이블 수 */
    public static final int MAX_TABLE_COUNT = 6;
    public static final int QUEUE_CAPACITY = 3;
    public static final int ARRIVAL_GAP_MIN_MS = 4000;
    public static final int ARRIVAL_GAP_MAX_MS = 7000;
    public static final int PATIENCE_MS = 45000;
    public static final int EAT_MS = 5000;
    public static final double TIP_RATE = 0.5;
    public static final int PLAYER_SPEED = 230;
    public static final int INPUT_TICK_MS = 40;
    /** 콤보 유지 시간: 마지막 서빙 후 이 시간 안에 다음 서빙이 없으면 콤보 끊김 */
    public static final int COMBO_WINDOW_MS = 20000;
    /** 콤보 1회당 팁 추가 비율과 최대 비율 (2콤보 +10%, 6콤보부터 +50%) */
    public static final double COMBO_TIP_STEP = 0.1;
    public static final double COMBO_TIP_MAX = 0.5;
    /** 음식 폐기 벌점 비율 (메뉴 가격 기준, 골드는 0 아래로 내려가지 않음) */
    public static final double DISCARD_PENALTY_RATE = 0.3;
    /** 결과 별점 기준 만족도 (1개, 2개, 3개) */
    public static final int[] STAR_SATISFACTION = {50, 70, 85};
}
