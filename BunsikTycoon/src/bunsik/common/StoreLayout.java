package bunsik.common;

import java.util.List;

/** 논리 좌표. 화면은 이 좌표계를 비율에 맞춰 확대/축소한다. */
public final class StoreLayout {
    private StoreLayout() { }
    public record Position(int x, int y) { }
    public record CookStation(Menu menu, Position position) { }
    public static final int WIDTH = 640, HEIGHT = 480;
    public static final int PLAYER_RADIUS = 14;
    public static final Position KITCHEN = new Position(550, 230);
    public static final List<CookStation> COOK_STATIONS = List.of(
            new CookStation(Menu.TTEOKBOKKI, new Position(550, 142)),
            new CookStation(Menu.GIMBAP, new Position(550, 193)),
            new CookStation(Menu.SUNDAE, new Position(550, 244)),
            new CookStation(Menu.TWIGIM, new Position(550, 295)),
            new CookStation(Menu.EOMUK, new Position(550, 346)));
    public static final Position DISCARD = new Position(562, 396);
    public static final Position DISH_BIN = new Position(562, 444);
    public static final Position DISCARD_DISPLAY = DISCARD;
    public static final Position DISH_BIN_DISPLAY = DISH_BIN;
    public static final int KITCHEN_TARGET_REACH = 24;
    // 조리대 위아래 판정 폭 (조리대 간격 51px보다 충분히 좁게 두어 옆 메뉴로 바뀌기 전 빈 구간 확보)
    public static final int STATION_REACH_Y = 18;
    // 폐기 위치, 설거지통 위아래 판정 폭 (두 위치 간격 48px 사이에 24px 빈 구간 확보)
    public static final int KITCHEN_TARGET_REACH_Y = 12;
    public static final int TABLE_REACH = 70;
    public static final Position SPAWN = new Position(430, 265);
    // 기본 테이블 4개 배치 (홀 2열)
    public static final List<Position> TABLES = List.of(new Position(210, 218),
            new Position(370, 218), new Position(210, 390), new Position(370, 390));
    // 테이블 추가 후 6개 배치 (홀 3열, 기존 4개를 왼쪽으로 옮기고 오른쪽 열에 5, 6번)
    public static final List<Position> EXPANDED_TABLES = List.of(new Position(155, 218),
            new Position(290, 218), new Position(155, 390), new Position(290, 390),
            new Position(425, 218), new Position(425, 390));

    /** 열린 테이블 수에 맞는 좌표 (4개는 기본 배치, 5~6개는 3열 배치, 서버 판정과 화면 공통) */
    public static List<Position> tablesFor(int count) {
        return count <= TABLES.size() ? TABLES : EXPANDED_TABLES.subList(0, count);
    }
    public static final List<Position> QUEUE = List.of(new Position(55, 210),
            new Position(55, 265), new Position(55, 320));
    // 화면 표시용 손님 입장점과 테이블 뒤 좌석 기준. 서버 판정 좌표는 바꾸지 않는다.
    public static final Position CUSTOMER_ENTRY = new Position(55, 430);
    public static final int CUSTOMER_SEAT_OFFSET_Y = 35;
    public static int clampX(int x) { return Math.max(PLAYER_RADIUS, Math.min(WIDTH - PLAYER_RADIUS, x)); }
    public static int clampY(int y) { return Math.max(120, Math.min(HEIGHT - PLAYER_RADIUS, y)); }
    public static double distance(Position position, int x, int y) {
        return Math.hypot(x - position.x(), y - position.y());
    }

    /** 서 있는 조리대 (가로는 KITCHEN_TARGET_REACH, 세로는 STATION_REACH_Y 안, 서버 판정과 화면 안내 공통) */
    public static CookStation nearestStation(int x, int y) {
        CookStation nearest = null;
        int best = STATION_REACH_Y;
        for (CookStation station : COOK_STATIONS) {
            int dy = Math.abs(y - station.position().y());
            if (Math.abs(x - station.position().x()) < KITCHEN_TARGET_REACH && dy < best) {
                nearest = station;
                best = dy;
            }
        }
        return nearest;
    }

    /** 폐기 위치, 설거지통 판정 (가로는 KITCHEN_TARGET_REACH, 세로는 KITCHEN_TARGET_REACH_Y 안, 서버 판정과 화면 안내 공통) */
    public static boolean nearKitchenTarget(Position target, int x, int y) {
        return Math.abs(x - target.x()) < KITCHEN_TARGET_REACH && Math.abs(y - target.y()) < KITCHEN_TARGET_REACH_Y;
    }
}
