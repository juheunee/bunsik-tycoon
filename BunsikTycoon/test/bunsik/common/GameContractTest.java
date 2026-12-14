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
        // 다섯 메뉴마다 발바닥 판정 영역이 따로 있고 조리대 사이에는 빈 구간이 남는다.
        var stations = StoreLayout.COOK_STATIONS;
        for (int i = 0; i < stations.size(); i++) {
            var station = stations.get(i);
            var feet = station.footBounds();
            int offset = StoreLayout.CHEF_FOOT_OFFSET_Y;
            check(StoreLayout.nearestStation(feet.x(), feet.y() - offset) == station);
            check(StoreLayout.nearestStation(feet.x() + feet.width() - 1,
                    feet.y() + feet.height() - 1 - offset) == station);
            check(StoreLayout.nearestStation(feet.x() - 1, station.position().y()) == null);
            check(StoreLayout.nearestStation(feet.x() + feet.width(), station.position().y()) == null);
            if (i + 1 < stations.size()) {
                int gapY = feet.y() + feet.height() - offset;
                check(StoreLayout.nearestStation(station.position().x(), gapY) == null);
            }
        }
        // 싱크대에 발을 두면 몸통이 화면 밖으로 내려가지 않아도 상호작용한다.
        var bin = StoreLayout.DISH_BIN;
        var trash = StoreLayout.DISCARD;
        var binBody = StoreLayout.DISH_BIN_INTERACT;
        check(StoreLayout.nearKitchenTarget(bin, binBody.x(), binBody.y()));
        check(binBody.y() + StoreLayout.CHEF_FOOT_OFFSET_Y < StoreLayout.HEIGHT);
        check(!StoreLayout.nearKitchenTarget(bin, bin.x(), bin.y()));
        check(StoreLayout.nearKitchenTarget(trash, trash.x(), trash.y()));
        check(!StoreLayout.nearKitchenTarget(trash, trash.x(), binBody.y()));
        System.out.println("GameContractTest: PASS");
    }
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
}
