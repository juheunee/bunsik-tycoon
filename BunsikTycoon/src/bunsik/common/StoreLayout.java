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
    /** position: 조리대 왼쪽 벽 앞에서 이 메뉴로 인식되는 요리사 위치, bounds: 화면에 그리는 조리대 칸 */
    public record CookStation(Menu menu, Position position, Bounds bounds) { }
    public static final int WIDTH = 640, HEIGHT = 480;
    public static final int PLAYER_RADIUS = 14;
    // 요리사 PNG를 (x-30, y-47)에 60x90으로 그리므로 발바닥은 y+43에 있다.
    public static final int CHEF_FOOT_OFFSET_Y = 43;
    // 조리대 칸의 왼쪽 벽 x와 요리사 몸 절반 폭, 요리사 중심 x는 벽 앞(KITCHEN_STAND_X)까지만 이동
    public static final int KITCHEN_WALL_X = 497;
    public static final int CHEF_HALF_WIDTH = 27;
    public static final int KITCHEN_STAND_X = KITCHEN_WALL_X - CHEF_HALF_WIDTH;
    // 조리대가 놓인 구간의 아래 끝 y, 이보다 아래(폐기, 설거지통)는 칸 안으로 들어가 사용
    public static final int STATION_AREA_BOTTOM = 368;
    public static final List<CookStation> COOK_STATIONS = List.of(
            new CookStation(Menu.TTEOKBOKKI, new Position(KITCHEN_STAND_X, 120), new Bounds(497, 120, 134, 44)),
            new CookStation(Menu.GIMBAP, new Position(KITCHEN_STAND_X, 150), new Bounds(497, 171, 134, 44)),
            new CookStation(Menu.SUNDAE, new Position(KITCHEN_STAND_X, 201), new Bounds(497, 222, 134, 44)),
            new CookStation(Menu.TWIGIM, new Position(KITCHEN_STAND_X, 252), new Bounds(497, 273, 134, 44)),
            new CookStation(Menu.EOMUK, new Position(KITCHEN_STAND_X, 303), new Bounds(497, 324, 134, 44)));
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
    /**
     * 이동 목표를 화면 안으로 자르고 조리대 칸 안으로는 들어가지 못하게 막음 (서버 판정과 화면 이동 공통)
     * 벽 바깥에서 오면 벽 앞에 세우고, 칸 아래쪽(폐기, 설거지통)에서 위로 오면 조리대 구간 아래 끝에 세움
     */
    public static Position move(int fromX, int fromY, int toX, int toY) {
        int x = clampX(toX), y = clampY(toY);
        if (x <= KITCHEN_STAND_X || y + CHEF_FOOT_OFFSET_Y >= STATION_AREA_BOTTOM) return new Position(x, y);
        if (fromX <= KITCHEN_STAND_X) return new Position(KITCHEN_STAND_X, y);
        return new Position(x, STATION_AREA_BOTTOM - CHEF_FOOT_OFFSET_Y);
    }
    public static double distance(Position position, int x, int y) {
        return Math.hypot(x - position.x(), y - position.y());
    }

    /** 조리대 왼쪽 벽에 붙은 요리사의 발 높이가 조리대 칸 높이 안이면 그 메뉴 (조리대 사이 빈 구간은 없음) */
    // 주방 앞에서 요리사의 발이 어느 메뉴 칸에 들어가는지 확인한다.
    public static CookStation nearestStation(int x, int y) {
        if (x < KITCHEN_STAND_X) return null;
        int footY = y + CHEF_FOOT_OFFSET_Y;
        for (CookStation station : COOK_STATIONS) {
            var b = station.bounds();
            if (footY >= b.y() && footY < b.y() + b.height()) return station;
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
