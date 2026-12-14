package bunsik.client.render;

import bunsik.client.render.ChefWalk.Facing;

/** 요리사 걸음 계산: 이동 방향, 12px마다 바뀌는 걸음, 멈춤과 순간 이동 시 초기화 확인 */
public final class ChefWalkTest {
    public static void main(String[] args) {
        testDirection();
        testStepCycle();
        testStopAfterPause();
        testJumpResets();
        System.out.println("ChefWalkTest: PASS");
    }

    // 가로와 세로 이동량이 같으면 좌우 방향 우선
    private static void testDirection() {
        check(ChefWalk.direction(5, 0) == Facing.RIGHT, "right");
        check(ChefWalk.direction(-5, 0) == Facing.LEFT, "left");
        check(ChefWalk.direction(0, -5) == Facing.BACK, "up is back");
        check(ChefWalk.direction(0, 5) == Facing.FRONT, "down is front");
        check(ChefWalk.direction(5, 5) == Facing.RIGHT, "diagonal tie is horizontal");
        check(ChefWalk.direction(-3, 5) == Facing.FRONT, "mostly down is front");
    }

    // 6px씩 오른쪽 이동: 누적 거리 12px마다 1, 0, -1, 0 순서로 걸음 변화
    private static void testStepCycle() {
        ChefWalk walk = new ChefWalk();
        walk.observe(100, 200, 0);
        check(walk.facing() == Facing.FRONT && walk.step() == 0, "first observe stands facing front");
        int[] expected = {1, 0, 0, -1, -1, 0, 0, 1};
        for (int i = 0; i < expected.length; i++) {
            walk.observe(106 + i * 6, 200, 100L * (i + 1));
            check(walk.facing() == Facing.RIGHT, "moving right faces right");
            check(walk.step() == expected[i], "step after " + (i + 1) * 6 + "px");
        }
    }

    // 마지막 이동 후 110ms 넘게 제자리면 서 있는 자세, 바라보던 방향은 유지
    private static void testStopAfterPause() {
        ChefWalk walk = new ChefWalk();
        walk.observe(100, 200, 0);
        walk.observe(100, 194, 100);
        check(walk.facing() == Facing.BACK && walk.step() == 1, "moving up starts a step");
        walk.observe(100, 194, 210);
        check(walk.step() == 1, "short pause keeps the step");
        walk.observe(100, 194, 211);
        check(walk.step() == 0 && walk.facing() == Facing.BACK, "long pause stands, facing kept");
        walk.observe(100, 200, 300);
        check(walk.facing() == Facing.FRONT && walk.step() == 1, "walking again restarts from the first step");
    }

    // 80px 넘게 한 번에 바뀌면(상태 동기화, 재시작) 걷기로 보지 않고 정면 자세로 초기화
    private static void testJumpResets() {
        ChefWalk walk = new ChefWalk();
        walk.observe(100, 200, 0);
        walk.observe(94, 200, 100);
        check(walk.facing() == Facing.LEFT && walk.step() == 1, "moving left");
        walk.observe(300, 200, 200);
        check(walk.facing() == Facing.FRONT && walk.step() == 0, "jump resets pose");
        walk.observe(306, 200, 300);
        check(walk.facing() == Facing.RIGHT && walk.step() == 1, "walk restarts after jump");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
