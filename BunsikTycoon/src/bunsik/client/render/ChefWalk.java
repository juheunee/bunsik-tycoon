package bunsik.client.render;

/** 한 식당의 화면상 이동 거리로 걸음을 맞춘다. 서버 좌표는 변경하지 않는다. */
public final class ChefWalk {
    public enum Facing { FRONT, BACK, LEFT, RIGHT }
    private int x, y;
    private double distance;
    private long lastMoveMs;
    private boolean initialized;
    private Facing facing = Facing.FRONT;
    private int step;

    public void observe(int nextX, int nextY, long nowMs) {
        int dx = nextX - x, dy = nextY - y;
        x = nextX;
        y = nextY;
        // 처음 표시하거나 위치가 크게 바뀌면 그 거리를 걸음 수에 넣지 않는다.
        if (!initialized || Math.hypot(dx,dy) > 80) {
            initialized = true;
            facing = Facing.FRONT;
            distance = step = 0;
        } else if (dx != 0 || dy != 0) {
            facing = direction(dx,dy);
            distance += Math.hypot(dx,dy);
            step = switch ((int)(distance / 12) % 4) {
                case 0 -> 1;
                case 2 -> -1;
                default -> 0;
            };
            lastMoveMs = nowMs;
        } else if (nowMs - lastMoveMs > 110) {
            step = 0;
            distance = 0;
        }
    }

    public Facing facing() { return facing; }
    public int step() { return step; }
    static Facing direction(int dx,int dy) {
        return Math.abs(dx) >= Math.abs(dy)
                ? (dx < 0 ? Facing.LEFT : Facing.RIGHT)
                : (dy < 0 ? Facing.BACK : Facing.FRONT);
    }
}
