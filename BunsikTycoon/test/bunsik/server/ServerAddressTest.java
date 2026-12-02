package bunsik.server;

import bunsik.server.ServerFrame.Adapter;
import java.util.List;

/** 서버 창의 다른 노트북용 IP 선택 기준 검사 */
public final class ServerAddressTest {
    public static void main(String[] args) {
        Adapter wifi = new Adapter("wlan0", "Intel(R) Wi-Fi 6 AX201", "10.30.1.39");
        Adapter ethernet = new Adapter("eth3", "Realtek PCIe GbE Family Controller", "192.168.0.12");
        Adapter noAddress = new Adapter("eth5", "Realtek USB GbE", "169.254.116.119");
        Adapter virtual = new Adapter("eth7", "Hyper-V Virtual Ethernet Adapter", "172.24.48.1");
        Adapter vmware = new Adapter("eth9", "VMware Virtual Ethernet Adapter for VMnet8", "192.168.56.1");

        check(ServerFrame.pickAddress(List.of(noAddress, wifi)).equals("10.30.1.39"), "169.254 excluded");
        check(ServerFrame.pickAddress(List.of(ethernet, wifi)).equals("10.30.1.39"), "wireless first");
        check(ServerFrame.pickAddress(List.of(virtual, vmware, ethernet)).equals("192.168.0.12"), "virtual adapters excluded");
        check(ServerFrame.pickAddress(List.of(noAddress, virtual)).equals("네트워크 연결 없음"), "no usable address");
        check(ServerFrame.pickAddress(List.of()).equals("네트워크 연결 없음"), "no adapter");
        System.out.println("ServerAddressTest: PASS (169.254 and virtual excluded, wireless first)");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
