package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.client.render.DowntownInterior;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;

import java.awt.Graphics2D;

/** 조리대별 상태와 주방 상호작용 위치를 표시한다. */
final class KitchenOverlay {
    private KitchenOverlay() { }

    static void paint(Graphics2D g, StoreSnapshot state, DowntownInterior interior) {
        if (interior == null) Sprites.stationKitchen(g);
        else Sprites.downtownKitchen(g, interior);
        for (var station : StoreLayout.COOK_STATIONS) {
            var menu = station.menu();
            Long remaining = state.stations().get(menu);
            Sprites.cookStation(g, station, remaining);
        }
        var discard = StoreLayout.DISCARD_DISPLAY;
        Sprites.kitchenBin(g, discard.x(), discard.y(), "폐기");
        var dishBin = StoreLayout.DISH_BIN_DISPLAY;
        Sprites.kitchenBin(g, dishBin.x(), dishBin.y(), "설거지통");
    }
}
