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
        // 조리대 판정: 중심에서 위아래 18px 미만만 해당 메뉴, 두 메뉴 사이는 어느 메뉴도 아님
        int x = StoreLayout.COOK_STATIONS.getFirst().position().x();
        int twigim = StoreLayout.COOK_STATIONS.get(3).position().y();
        int eomuk = StoreLayout.COOK_STATIONS.get(4).position().y();
        check(StoreLayout.nearestStation(x, eomuk).menu() == Menu.EOMUK);
        check(StoreLayout.nearestStation(x, eomuk - 17).menu() == Menu.EOMUK);
        check(StoreLayout.nearestStation(x, (twigim + eomuk) / 2) == null);
        check(StoreLayout.nearestStation(x, twigim + 17).menu() == Menu.TWIGIM);
        check(StoreLayout.nearestStation(x + 30, twigim) == null);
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
