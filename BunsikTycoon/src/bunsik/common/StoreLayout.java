package bunsik.common;

import java.util.List;

/** 논리 좌표. 화면은 이 좌표계를 비율에 맞춰 확대/축소한다. */
public final class StoreLayout {
    private StoreLayout() { }
    public record Position(int x, int y) { }
    public record Bounds(int x, int y, int width, int height) {
        public boolean contains(int px, int py) {
            return px >= x && px < x + width && py >= y && py < y + height;
        }
    }
    public record CookStation(Menu menu, Position position, Bounds bounds, Bounds footBounds) { }
    public static final int WIDTH = 640, HEIGHT = 480;
    public static final int PLAYER_RADIUS = 14;
    // 요리사 PNG를 (x-30, y-47)에 60x90으로 그리므로 발바닥은 y+43에 있다.
    public static final int CHEF_FOOT_OFFSET_Y = 43;
    public static final Position KITCHEN = new Position(550, 230);
    public static final List<CookStation> COOK_STATIONS = List.of(
            new CookStation(Menu.TTEOKBOKKI, new Position(550, 142), new Bounds(497, 120, 134, 44), new Bounds(497, 180, 134, 28)),
            new CookStation(Menu.GIMBAP, new Position(550, 193), new Bounds(497, 171, 134, 44), new Bounds(497, 231, 134, 28)),
            new CookStation(Menu.SUNDAE, new Position(550, 244), new Bounds(497, 222, 134, 44), new Bounds(497, 282, 134, 28)),
            new CookStation(Menu.TWIGIM, new Position(550, 295), new Bounds(497, 273, 134, 44), new Bounds(497, 333, 134, 28)),
            new CookStation(Menu.EOMUK, new Position(550, 346), new Bounds(497, 324, 134, 44), new Bounds(497, 384, 134, 28)));
    public static final Position DISCARD = new Position(562, 396);
    public static final Position DISH_BIN = new Position(562, 444);
    public static final Position DISCARD_DISPLAY = DISCARD;
    public static final Position DISH_BIN_DISPLAY = DISH_BIN;
    public static final Bounds DISCARD_FOOT_BOUNDS = new Bounds(541, 420, 42, 23);
    public static final Bounds DISH_BIN_FOOT_BOUNDS = new Bounds(516, 449, 92, 31);
    public static final Position DISH_BIN_INTERACT = new Position(562, 415);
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

    /** 메뉴별 조리대 앞에 발을 두면 해당 메뉴를 선택한다. 조리대 사이에는 빈 구간이 있다. */
    public static CookStation nearestStation(int x, int y) {
        int footY = y + CHEF_FOOT_OFFSET_Y;
        for (CookStation station : COOK_STATIONS) {
            if (station.footBounds().contains(x, footY)) return station;
        }
        return null;
    }

    /** 폐기 위치와 설거지통도 캐릭터의 발바닥 좌표로 판정한다. */
    public static boolean nearKitchenTarget(Position target, int x, int y) {
        Bounds bounds = target.equals(DISCARD) ? DISCARD_FOOT_BOUNDS
                : target.equals(DISH_BIN) ? DISH_BIN_FOOT_BOUNDS : null;
        return bounds != null && bounds.contains(x, y + CHEF_FOOT_OFFSET_Y);
    }
}
