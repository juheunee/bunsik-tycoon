package bunsik.client.ui;

import bunsik.common.Menu;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;
import bunsik.common.StoreSnapshot.Hand;
import java.util.List;

/** 강조할 조리대가 서버 판정(nearestStation)과 같고, 두 손이 차 있으면 강조가 없는지 확인 */
public final class StationHighlightTest {
    public static void main(String[] args) {
        StoreSnapshot empty = StoreSnapshot.empty();
        StoreSnapshot oneHand = withHands(empty, new Hand(Menu.GIMBAP, false), Hand.EMPTY);
        StoreSnapshot fullHands = withHands(empty, new Hand(Menu.GIMBAP, false), Hand.DISH);
        int offset = StoreLayout.CHEF_FOOT_OFFSET_Y;
        for (var station : StoreLayout.COOK_STATIONS) {
            var feet = station.footBounds();
            int x = feet.x() + feet.width() / 2, y = feet.y() + feet.height() / 2 - offset;
            check(KitchenOverlay.selectedStation(empty, x, y) == station, station.menu() + " highlighted");
            check(KitchenOverlay.selectedStation(oneHand, x, y) == station, station.menu() + " highlighted with one free hand");
            check(KitchenOverlay.selectedStation(fullHands, x, y) == null, station.menu() + " not highlighted with full hands");
            int gapY = feet.y() + feet.height() - offset;
            check(KitchenOverlay.selectedStation(empty, x, gapY) == StoreLayout.nearestStation(x, gapY),
                    "highlight follows server judgement below " + station.menu());
        }
        var trash = StoreLayout.DISCARD;
        check(KitchenOverlay.selectedStation(empty, trash.x(), trash.y()) == null, "trash is not a station");
        System.out.println("StationHighlightTest: PASS");
    }

    private static StoreSnapshot withHands(StoreSnapshot s, Hand left, Hand right) {
        return new StoreSnapshot(s.slot(), s.timeLeftMs(), s.gold(), s.servedCustomers(), s.sales(), s.satisfaction(),
                s.chefX(), s.chefY(), s.facingLeft(), List.of(left, right), s.stations(), s.tables(), s.queue());
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
