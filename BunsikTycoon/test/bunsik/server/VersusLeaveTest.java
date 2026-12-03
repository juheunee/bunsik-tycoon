package bunsik.server;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import javax.swing.SwingUtilities;

/** 경쟁 중 상대 퇴장 시 남은 플레이어가 받는 LOBBY 횟수와 순서를 실제 서버로 검사 */
public final class VersusLeaveTest {
    public static void main(String[] args) throws Exception {
        // 실패해도 서버 스레드가 남아 멈추지 않도록 종료 코드로 끝냄
        try {
            run();
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(1);
        }
        System.exit(0);
    }

    private static void run() throws Exception {
        int port;
        try (var probe = new ServerSocket(0)) {
            port = probe.getLocalPort();
        }
        var task = new FutureTask<>(ServerFrame::new);
        SwingUtilities.invokeAndWait(task);
        GameServer server = new GameServer(task.get(), port);
        server.start();

        // 카운트다운 중 퇴장: GAME_OVER 없이 준비 해제 LOBBY 한 번
        try (Client a = new Client(port, "차민"); Client b = new Client(port, "홍길동")) {
            startMatch(a, b);
            a.waitFor("COUNTDOWN|2");
            b.send("LEAVE");
            List<String> after = a.collect(1500);
            check(count(after, "LOBBY|") == 1 && after.contains(lobbyOf(a)), "countdown leave: one LOBBY " + after);
            check(count(after, "GAME_OVER|") == 0, "countdown leave: no GAME_OVER " + after);
        }
        // 이전 두 연결의 대기실 정리 대기
        Thread.sleep(300);

        // 영업 중 퇴장: GAME_OVER 다음에 LOBBY 한 번, GAME_OVER 전 LOBBY 없음
        try (Client a = new Client(port, "차민"); Client b = new Client(port, "홍길동")) {
            startMatch(a, b);
            a.waitFor("COUNTDOWN|0");
            b.send("LEAVE");
            List<String> after = a.collect(4500);
            int gameOver = indexOf(after, "GAME_OVER|0|");
            check(gameOver >= 0, "playing leave: GAME_OVER " + after);
            check(count(after.subList(0, gameOver), "LOBBY|") == 0, "playing leave: no LOBBY before GAME_OVER");
            check(count(after, "LOBBY|") == 1, "playing leave: one LOBBY " + after);
        }

        server.shutdown();
        System.out.println("VersusLeaveTest: PASS (countdown leave, playing leave, one LOBBY each)");
    }

    private static void startMatch(Client a, Client b) throws Exception {
        a.send("HELLO|" + a.name + "|VERSUS");
        a.id = a.waitFor("WELCOME|").substring("WELCOME|".length());
        b.send("HELLO|" + b.name + "|VERSUS");
        a.waitFor("LOBBY|");
        a.waitFor("LOBBY|");
        a.send("READY|true");
        b.send("READY|true");
        a.waitFor("START|");
    }

    // 남은 플레이어만 있는 준비 해제 대기실
    private static String lobbyOf(Client a) {
        return "LOBBY|" + a.id + ":" + a.name + ":false";
    }

    private static int count(List<String> lines, String prefix) {
        return (int) lines.stream().filter(l -> l.startsWith(prefix)).count();
    }

    private static int indexOf(List<String> lines, String prefix) {
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).startsWith(prefix)) return i;
        }
        return -1;
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }

    /** 시험용 접속자 (STATE, STORE_INFO, PING은 건너뜀) */
    private static final class Client implements AutoCloseable {
        final String name;
        String id;
        final Socket socket;
        final BufferedReader in;
        final BufferedWriter out;

        Client(int port, String name) throws Exception {
            this.name = name;
            socket = new Socket("127.0.0.1", port);
            socket.setSoTimeout(200);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            out = new BufferedWriter(new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8));
        }

        void send(String line) throws Exception {
            out.write(line);
            out.newLine();
            out.flush();
        }

        String waitFor(String prefix) throws Exception {
            long until = System.currentTimeMillis() + 5000;
            while (System.currentTimeMillis() < until) {
                String line = next();
                if (line != null && line.startsWith(prefix)) return line;
            }
            throw new AssertionError("no " + prefix);
        }

        List<String> collect(long ms) throws Exception {
            List<String> lines = new ArrayList<>();
            long until = System.currentTimeMillis() + ms;
            while (System.currentTimeMillis() < until) {
                String line = next();
                if (line != null) lines.add(line);
            }
            return lines;
        }

        // 서버 하트비트 시간 제한에 걸리지 않도록 읽을 때마다 PING 응답
        private String next() throws Exception {
            try {
                String line = in.readLine();
                if (line == null) throw new AssertionError("closed");
                if (line.equals("PING")) {
                    send("PING");
                    return null;
                }
                return line.startsWith("STATE|") || line.startsWith("STORE_INFO|") ? null : line;
            } catch (SocketTimeoutException e) {
                return null;
            }
        }

        @Override
        public void close() throws Exception {
            socket.close();
        }
    }
}
