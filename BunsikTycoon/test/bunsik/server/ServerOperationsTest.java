package bunsik.server;

import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.FutureTask;
import javax.swing.SwingUtilities;

/** 관리자 명령(status, help)과 비정상 이동 무시를 실제 서버와 소켓으로 검사 */
public final class ServerOperationsTest {
    public static void main(String[] args) throws Exception {
        int port;
        try (var probe = new ServerSocket(0)) {
            port = probe.getLocalPort();
        }
        var task = new FutureTask<>(ServerFrame::new);
        SwingUtilities.invokeAndWait(task);
        GameServer server = new GameServer(task.get(), port);
        server.start();
        try (Socket socket = new Socket("127.0.0.1", port)) {
            socket.setSoTimeout(5000);
            var in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            var out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
            check(server.command("help").contains("status") && server.command("abc").contains("알 수 없는 명령"), "help, unknown command");
            send(out, "HELLO|운영|SOLO");
            waitFor(in, "COUNTDOWN|0");
            check(server.command("status").startsWith("접속자 1명, 진행 중인 게임방 1개")
                    && server.command("status").contains("운영 (게임 중)"), "status during solo game: " + server.command("status"));

            // 시작 위치에서 약 300px 떨어진 곳으로 순간 이동 요청은 무시
            send(out, "MOVE|150|140|false");
            StoreSnapshot afterJump = nextState(in);
            check(afterJump.chefX() == StoreLayout.SPAWN.x() && afterJump.chefY() == StoreLayout.SPAWN.y(),
                    "teleport ignored: " + afterJump.chefX() + "," + afterJump.chefY());
            // 가까운 이동은 그대로 반영
            send(out, "MOVE|" + (StoreLayout.SPAWN.x() + 10) + "|" + StoreLayout.SPAWN.y() + "|false");
            StoreSnapshot afterStep = nextState(in);
            check(afterStep.chefX() == StoreLayout.SPAWN.x() + 10, "normal step accepted: " + afterStep.chefX());

            send(out, "LEAVE");
        }
        Thread.sleep(300);
        check(server.command("status").startsWith("접속자 0명, 진행 중인 게임방 0개"), "room removed after leave: " + server.command("status"));
        server.shutdown();
        System.out.println("ServerOperationsTest: PASS (help, status, move validation, room cleanup)");
        System.exit(0);
    }

    private static void send(BufferedWriter out, String line) throws Exception {
        out.write(line);
        out.newLine();
        out.flush();
    }

    private static void waitFor(BufferedReader in, String prefix) throws Exception {
        String line;
        do {
            line = in.readLine();
            if (line == null) throw new AssertionError("closed before " + prefix);
        } while (!line.startsWith(prefix));
    }

    // 요청이 처리된 다음 틱의 STATE (현재 틱 STATE 하나는 건너뜀)
    private static StoreSnapshot nextState(BufferedReader in) throws Exception {
        waitFor(in, "STATE|");
        String line;
        do {
            line = in.readLine();
        } while (!line.startsWith("STATE|"));
        return StoreSnapshot.fromMessage(Message.parse(line));
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
