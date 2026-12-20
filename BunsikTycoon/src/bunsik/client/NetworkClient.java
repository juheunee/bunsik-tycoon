package bunsik.client;

import bunsik.common.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import java.util.function.Consumer;
import javax.swing.SwingUtilities;

/** 접속, 송신, 수신은 EDT 밖에서 실행 (접속마다 새 객체 사용) */
public final class NetworkClient implements AutoCloseable {
    private final ExecutorService sender = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "game-sender"); t.setDaemon(true); return t;
    });
    // 2초마다 PING 전송 (서버가 6초 동안 메시지 없는 접속을 끊으므로 대기실과 정지 중에도 연결 유지)
    private final ScheduledExecutorService heartbeat = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "client-heartbeat"); t.setDaemon(true); return t;
    });
    private final Consumer<Message> receiver;
    private final Consumer<String> disconnected;
    private volatile Socket socket;
    private volatile boolean closed, leaving;
    private boolean started;
    private BufferedWriter writer;

    public NetworkClient(Consumer<Message> receiver, Consumer<String> disconnected) {
        this.receiver = receiver; this.disconnected = disconnected;
    }
    public void connect(AppConfig config, String nickname) {
        connect(config.serverHost(), config.serverPort(), config.connectTimeoutMs(), nickname, "SOLO");
    }
    // 송신 스레드에서 소켓을 연결하고 닉네임과 게임 모드를 HELLO로 먼저 보낸다.
    public synchronized void connect(String host, int port, int timeoutMs, String nickname, String mode) {
        if (closed || started) throw new IllegalStateException("Connection already started or closed");
        if (host == null || host.isBlank() || port < 1 || port > 65535 || timeoutMs < 1
                || nickname == null || nickname.isBlank() || nickname.length() > 20
                || !("SOLO".equals(mode) || "VERSUS".equals(mode))) {
            throw new IllegalArgumentException("Invalid connection settings");
        }
        started = true;
        sender.execute(() -> {
            try {
                Socket connection = new Socket();
                socket = connection;
                if (closed) { connection.close(); return; }
                connection.connect(new InetSocketAddress(host, port), timeoutMs);
                if (leaving) { close(); return; }
                connection.setTcpNoDelay(true);
                // 서버도 2초마다 PING을 보내므로 6초 동안 수신이 없으면 끊긴 것으로 판단
                connection.setSoTimeout(6000);
                writer = new BufferedWriter(new OutputStreamWriter(connection.getOutputStream(), StandardCharsets.UTF_8));
                write(new Message(MessageType.HELLO, nickname, mode));
                Thread reader = new Thread(() -> read(connection), "game-receiver");
                reader.setDaemon(true); reader.start();
                // 접속 직후 close()가 먼저 실행된 경우 예약 거절은 무시
                try { heartbeat.scheduleAtFixedRate(() -> send(new Message(MessageType.PING)), 2, 2, TimeUnit.SECONDS); }
                catch (RejectedExecutionException ignored) { }
            } catch (IOException | IllegalArgumentException e) { fail("접속 실패: " + e.getMessage()); }
        });
    }
    // 수신 스레드가 UTF-8로 한 줄씩 읽고, 화면 갱신은 invokeLater로 EDT에 맡긴다.
    private void read(Socket connection) {
        try (var input = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while (!closed && (line = input.readLine()) != null) {
                try {
                    Message message = Message.parse(line);
                    // EOF 전에 받은 메시지도 EDT에 순서대로 전달 (이전 접속의 메시지는 화면이 세션 번호로 거름)
                    SwingUtilities.invokeLater(() -> receiver.accept(message));
                } catch (IllegalArgumentException e) { fail("잘못된 서버 메시지"); return; }
            }
            fail("서버 연결이 종료되었습니다.");
        } catch (IOException e) { fail("서버 연결이 끊겼습니다."); }
    }
    // 여러 곳에서 보낸 명령이 섞이지 않도록 한 스레드에서 순서대로 쓴다.
    public void send(Message message) {
        if (closed || leaving) return;
        try { sender.execute(() -> {
            try { if (!closed && !leaving && writer != null) write(message); }
            catch (IOException e) { fail("전송 실패"); }
        }); } catch (RejectedExecutionException ignored) {
            // 이미 닫힌 연결이면 전송하지 않음
        }
    }
    /** 게임 행동 전송을 멈추고, 같은 송신 스레드로 LEAVE를 보낸 뒤 연결 종료 */
    public synchronized void leave() {
        if (closed || leaving) return;
        leaving = true;
        try {
            sender.execute(() -> {
                try {
                    if (!closed && writer != null) write(new Message(MessageType.LEAVE));
                } catch (IOException ignored) {
                    // LEAVE를 못 보내도 연결이 끊기면(EOF) 서버가 접속 정리
                } finally {
                    close();
                }
            });
        } catch (RejectedExecutionException e) {
            close();
        }
    }

    // 상대편이 readLine()으로 메시지를 구분하므로 한 줄을 쓸 때마다 바로 내보낸다.
    private void write(Message message) throws IOException {
        writer.write(message.encode()); writer.newLine(); writer.flush();
    }
    // 직접 나간 경우에는 연결 오류를 화면에 알리지 않는다.
    private synchronized void fail(String reason) {
        if (closed) return;
        boolean report = !leaving;
        close();
        if (report) SwingUtilities.invokeLater(() -> disconnected.accept(reason));
    }
    @Override public synchronized void close() {
        closed = true;
        heartbeat.shutdownNow();
        Socket connection = socket;
        if (connection != null) try { connection.close(); } catch (IOException ignored) {
            // 종료 중 닫기 실패는 더 처리할 것이 없음
        }
        // 소켓을 닫으면 막힌 입출력이 풀리고, 대기 중인 전송은 closed를 확인해 실행하지 않음
        // 송신 스레드가 실패 알림을 EDT에 넘길 수 있도록 interrupt 없이 종료
        sender.shutdown();
    }
}
