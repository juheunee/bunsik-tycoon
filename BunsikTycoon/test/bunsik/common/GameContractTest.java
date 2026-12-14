package bunsik.common;

public final class GameContractTest {
    public static void main(String[] args) {
        String line = "STATE|0|128000|214|7|6|84|300|296|true|TTEOKBOKKI|-|0|0|"
                + "WAITING_FOOD:TTEOKBOKKI:520:0:3,EATING:GIMBAP:-1:0:8,DIRTY:-:-1:41:0,WAITING_ORDER:-:820:0:13|900:5,250:16";
        var state = StoreSnapshot.fromMessage(Message.parse(line));
        check(state.hands().getFirst().menu() == Menu.TTEOKBOKKI);
        check(state.equals(StoreSnapshot.fromMessage(state.toMessage())));
        String current = state.toMessage().encode().replace("|TTEOKBOKKI|-|-|",
                "|TTEOKBOKKI|DISH|GIMBAP:2000,SUNDAE:0|");
        var carrying = StoreSnapshot.fromMessage(Message.parse(current));
        check(carrying.hands().getLast().dish());
        check(carrying.stations().get(Menu.GIMBAP) == 2000 && carrying.stations().get(Menu.SUNDAE) == 0);
        check(current.equals(carrying.toMessage().encode()));
        check(StoreSnapshot.empty().equals(StoreSnapshot.fromMessage(StoreSnapshot.empty().toMessage())));
        check(Menu.values().length == 5 && Menu.TWIGIM.cookTimeMs == 6000);
        for (String invalid : new String[]{line.replace("|true|", "|yes|"),
                line.replace(":520:", ":1001:"), line + "|extra", line.replace("TTEOKBOKKI", "UNKNOWN"),
                line.substring(0, line.lastIndexOf('|')) + "|900:5:0",
                current.replace("SUNDAE:0", "GIMBAP:0"), current.replace("SUNDAE:0", "SUNDAE:-1"),
                current.replace("|DISH|", "|UNKNOWN|")}) {
            try { StoreSnapshot.fromMessage(Message.parse(invalid)); throw new AssertionError(invalid); }
            catch (IllegalArgumentException expected) { }
        }
        check(StoreLayout.clampX(-100) == StoreLayout.PLAYER_RADIUS);
        check(StoreLayout.clampY(10000) < StoreLayout.HEIGHT);
        // 다섯 메뉴마다 보이는 조리대 전체가 해당 메뉴에 속하고, 조리대 사이에는 빈 구간이 남는다.
        var stations = StoreLayout.COOK_STATIONS;
        for (int i = 0; i < stations.size(); i++) {
            var station = stations.get(i);
            var bounds = station.bounds();
            check(StoreLayout.nearestStation(bounds.x(), bounds.y()) == station);
            check(StoreLayout.nearestStation(bounds.x() + bounds.width() - 1,
                    bounds.y() + bounds.height() - 1) == station);
            check(StoreLayout.nearestStation(bounds.x() - 1, station.position().y()) == null);
            check(StoreLayout.nearestStation(bounds.x() + bounds.width(), station.position().y()) == null);
            if (i + 1 < stations.size()) {
                int gapY = bounds.y() + bounds.height();
                check(StoreLayout.nearestStation(station.position().x(), gapY) == null);
            }
        }
        // 설거지통에서 위로 12px 이상 가면 설거지통이 아니고, 쓰레기통은 그보다 12px 더 올라가야 인식
        var bin = StoreLayout.DISH_BIN;
        var trash = StoreLayout.DISCARD;
        check(StoreLayout.nearKitchenTarget(bin, bin.x(), bin.y() - 11));
        check(!StoreLayout.nearKitchenTarget(bin, bin.x(), bin.y() - 12));
        check(!StoreLayout.nearKitchenTarget(trash, trash.x(), (bin.y() + trash.y()) / 2));
        check(StoreLayout.nearKitchenTarget(trash, trash.x(), trash.y() + 11));
        System.out.println("GameContractTest: PASS");
    }
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
}
