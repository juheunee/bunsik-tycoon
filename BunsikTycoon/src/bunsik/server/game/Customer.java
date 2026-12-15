package bunsik.server.game;

import bunsik.common.CustomerType;
import bunsik.common.Menu;

final class Customer {

    final int id;
    final Menu menu;
    final int look;
    final long arrivedAt;
    final CustomerType type;
    // 입장부터 서빙까지 기다릴 수 있는 시간 (VIP는 짧고 느긋한 손님은 김)
    final long patienceMs;

    boolean served;
    double patienceAtServe;
    // 서빙할 때의 콤보 수 (식사 후 팁 계산에 사용)
    int comboAtServe;
    long eatEndAt;

    Customer(int id, Menu menu, int look, long arrivedAt, CustomerType type, long patienceMs) {
        this.id = id;
        this.menu = menu;
        this.look = look;
        this.arrivedAt = arrivedAt;
        this.type = type;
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
