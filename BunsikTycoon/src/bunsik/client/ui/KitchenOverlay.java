package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.client.render.DowntownInterior;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;

import java.awt.Graphics2D;

/** 메뉴별 조리 상태와 음식 폐기 위치, 설거지통을 주방에 표시한다. */
final class KitchenOverlay {
    private KitchenOverlay() { }

    /** 강조할 조리대: 요리사가 선 메뉴 칸(서버 판정과 같은 기준), 두 손이 모두 차 있으면 없음 */
    static StoreLayout.CookStation selectedStation(StoreSnapshot state, int chefX, int chefY) {
        return state.hasFreeHand() ? StoreLayout.nearestStation(chefX, chefY) : null;
    }

    static void paint(Graphics2D g, StoreSnapshot state, DowntownInterior interior, StoreLayout.CookStation selected) {
        if (interior == null) Sprites.stationKitchen(g);
        else Sprites.downtownKitchen(g, interior);
        for (var station : StoreLayout.COOK_STATIONS) {
            var menu = station.menu();
            // null은 빈 조리대, 양수는 남은 조리 시간, 0은 조리 완료를 뜻한다.
            Long remaining = state.stations().get(menu);
            Sprites.cookStation(g, station, remaining, station == selected);
        }
        var discard = StoreLayout.DISCARD_DISPLAY;
        Sprites.kitchenBin(g, discard.x(), discard.y(), "폐기");
        var dishBin = StoreLayout.DISH_BIN_DISPLAY;
        Sprites.kitchenBin(g, dishBin.x(), dishBin.y(), "설거지통");
    }
}
