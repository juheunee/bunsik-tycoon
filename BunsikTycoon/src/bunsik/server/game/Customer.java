package bunsik.server.game;

import bunsik.common.Menu;

final class Customer {

    final int id;
    final Menu menu;
    final int look;
    final long arrivedAt;
    final boolean vip;
    // 입장부터 서빙까지 기다릴 수 있는 시간 (VIP는 일반보다 짧음)
    final long patienceMs;

    boolean served;
    double patienceAtServe;
    long eatEndAt;

    Customer(int id, Menu menu, int look, long arrivedAt, boolean vip, long patienceMs) {
        this.id = id;
        this.menu = menu;
        this.look = look;
        this.arrivedAt = arrivedAt;
        this.vip = vip;
        this.patienceMs = patienceMs;
    }

    /** 남은 인내심 (0.0~1.0, 서빙 후 고정) */
    double patience(long now) {
        if (served) {
            return patienceAtServe;
        }
        double p = 1.0 - (now - arrivedAt) / (double) patienceMs;
        return Math.max(0.0, Math.min(1.0, p));
    }
}