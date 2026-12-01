package bunsik.server;

import bunsik.common.GameConfig;
import bunsik.common.ChatMessages;
import bunsik.common.Message;
import bunsik.common.MessageType;
import bunsik.common.UpgradeType;
import bunsik.server.game.Store;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** 한 판 진행 (게임 상태 변경은 게임 루프 스레드 하나에서만) */
public final class GameRoom {

    private static final int TICK_MS = 100;
    private static final int COUNTDOWN_SEC = 3;
    /** 경쟁 중 상대 끊김 시 정지 후 종료까지 대기 시간 */
    private static final int LEFT_NOTICE_MS = 3000;
    // 이동 검증 여유: 네트워크 지연과 이동 전송 간격 고려
    private static final double MOVE_TOLERANCE_RATE = 1.5;
    private static final int MOVE_TOLERANCE_PX = 40;
    // 오래 멈춰 있다가 한 번에 멀리 이동하는 요청을 막는 경과 시간 상한
    private static final double MOVE_MAX_GAP_SEC = 0.5;

    private record Command(int slot, Message message) {
    }

    private final GameServer server;
    private final List<ClientHandler> players;
    private final Store[] stores;
    private final AtomicBoolean[] connected;
    private final boolean versus;
    private final Runnable onFinished;
    private final ConcurrentLinkedQueue<Command> commands = new ConcurrentLinkedQueue<>();
    private final ScheduledExecutorService loop;

    private volatile boolean finished;
    private long endAt = Long.MAX_VALUE;
    // 아래 상태는 게임 루프 스레드에서만 읽고 씀
    private boolean started;
    // 상대 끊김으로 종료 대기 중 (일시정지 해제와 새 정지 요청 거부)
    private boolean closing;
    // 게임 시계 = 실제 시각 - 정지했던 시간 합계 (정지 중이면 정지 시작 시각에 고정)
    private long pausedTotal;
    private long pausedAt = -1;
    // 슬롯별 마지막으로 인정한 이동의 게임 시각
    private final long[] lastMoveAt;

    /** onFinished: 게임 종료 후 실행할 작업 (없으면 null) */
    GameRoom(GameServer server, List<ClientHandler> players, boolean versus, Runnable onFinished) {
        this.server = server;
        this.players = players;
        this.versus = versus;
        this.onFinished = onFinished;
        long seed = System.nanoTime();
        this.stores = new Store[players.size()];
        this.connected = new AtomicBoolean[players.size()];
        this.lastMoveAt = new long[players.size()];
        for (int i = 0; i < players.size(); i++) {
            stores[i] = new Store(seed);
            connected[i] = new AtomicBoolean(true);
        }
        this.loop = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "game-room");
            t.setDaemon(true);
            return t;
        });
    }

    /** 정지 시간을 뺀 게임 시계 */
    private long gameNow() {
        long real = pausedAt >= 0 ? pausedAt : System.currentTimeMillis();
        return real - pausedTotal;
    }

    /** START 전송 -> 카운트다운 -> 시작 */
    void start() {
        server.roomStarted(this);
        String nick0 = players.get(0).nickname();
        String nick1 = players.size() > 1 ? players.get(1).nickname() : "-";
        for (int i = 0; i < players.size(); i++) {
            players.get(i).joinRoom(this, i);
            sendTo(i, new Message(MessageType.START, i, players.size(), nick0, nick1));
        }
        broadcastSnapshots(gameNow());

        for (int sec = COUNTDOWN_SEC; sec >= 1; sec--) {
            final int s = sec;
            loop.schedule(() -> broadcast(new Message(MessageType.COUNTDOWN, s)),
                    (COUNTDOWN_SEC - sec) * 1000L, TimeUnit.MILLISECONDS);
        }
        loop.schedule(this::begin, COUNTDOWN_SEC * 1000L, TimeUnit.MILLISECONDS);
    }

    private void begin() {
        if (finished) {
            return;
        }
        long now = gameNow();
        for (Store s : stores) {
            s.begin(now);
        }
        Arrays.fill(lastMoveAt, now);
        endAt = now + GameConfig.GAME_DURATION_MS;
        started = true;
        broadcast(new Message(MessageType.COUNTDOWN, 0));
        server.log("게임 시작 (" + (versus ? "경쟁 모드" : "혼자 하기") + ")");
        loop.scheduleAtFixedRate(this::tick, 0, TICK_MS, TimeUnit.MILLISECONDS);
    }

    /** 행동 대기줄 추가 (수신 스레드 호출용) */
    void enqueue(int slot, Message m) {
        if (slot >= 0 && slot < stores.length && !finished) {
            commands.add(new Command(slot, m));
        }
    }

    private void tick() {
        // 반복 실행 중단 방지용 전체 예외 처리
        try {
            if (finished) {
                return;
            }
            Command c;
            while ((c = commands.poll()) != null) {
                apply(c);
            }
            // PAUSE 요청이 시계를 바꿀 수 있으므로 행동 처리 뒤에 시각을 읽음
            long now = gameNow();
            if (pausedAt < 0) {
                for (int i = 0; i < stores.length; i++) {
                    stores[i].update(now);
                    for (Message e : stores[i].drainEvents()) {
                        sendTo(i, e);
                    }
                }
            }
            broadcastSnapshots(now);
            if (now >= endAt) {
                finish();
            }
        } catch (Exception e) {
            server.log("게임 루프 오류: " + e);
        }
    }

    private void apply(Command c) {
        Message m = c.message();
        try {
            if (m.type() == MessageType.CHAT) {
                if (versus && !closing && connected[c.slot()].get()) {
                    broadcast(ChatMessages.broadcast(players.get(c.slot()).id(), players.get(c.slot()).nickname(), m));
                }
            } else if (m.type() == MessageType.PAUSE) {
                setPaused(m.getBool(0));
            } else if (pausedAt < 0) {
                // MOVE와 INTERACT는 위치를 함께 보내므로 이동 가능 거리 확인 후 처리
                boolean hasPosition = m.type() == MessageType.MOVE || m.type() == MessageType.INTERACT;
                if (hasPosition && !validMove(c.slot(), m)) {
                    return;
                }
                stores[c.slot()].handle(m, gameNow());
            }
        } catch (IllegalArgumentException e) {
            server.log("잘못된 게임 요청 무시: " + m.encode());
        }
    }

    /** 마지막 위치에서 이동 속도로 갈 수 없는 거리면 무시 (허용 거리 = 속도 x 강화 배율 x 경과 시간 x 1.5 + 40px) */
    private boolean validMove(int slot, Message m) {
        long now = gameNow();
        Store store = stores[slot];
        double dist = Math.hypot(m.getInt(0) - store.playerX(), m.getInt(1) - store.playerY());
        double seconds = Math.min(MOVE_MAX_GAP_SEC, Math.max(0, now - lastMoveAt[slot]) / 1000.0);
        double speed = GameConfig.PLAYER_SPEED * UpgradeType.moveSpeedRate(store.level(UpgradeType.MOVE_SPEED));
        double allowed = speed * seconds * MOVE_TOLERANCE_RATE + MOVE_TOLERANCE_PX;
        if (dist > allowed) {
            server.log("비정상 이동 무시: " + players.get(slot).nickname() + " (" + Math.round(dist) + "px)");
            return false;
        }
        lastMoveAt[slot] = now;
        return true;
    }

    /** 일시정지와 재개 (혼자 하기 영업 중에만, 경쟁은 공정성 때문에 무시) */
    private void setPaused(boolean pause) {
        if (versus || !started || closing || pause == (pausedAt >= 0)) {
            return;
        }
        if (pause) {
            pausedAt = System.currentTimeMillis();
        } else {
            pausedTotal += System.currentTimeMillis() - pausedAt;
            pausedAt = -1;
        }
        broadcast(new Message(MessageType.PAUSE, pause));
        server.log("일시정지 " + (pause ? "시작" : "해제"));
    }

    private void broadcastSnapshots(long now) {
        for (int i = 0; i < stores.length; i++) {
            // 단계, VIP는 STATE 형식을 바꾸지 않도록 STATE 바로 앞의 STORE_INFO로 전송
            broadcast(stores[i].storeInfo(i).toMessage());
            broadcast(stores[i].snapshot(i, now).toMessage());
        }
    }

    private void finish() {
        endGame(versus ? compare(stores[0], stores[1]) : -2);
    }

    /** GAME_OVER|승자|인원|닉네임:만족도:판매:골드:손님 ... */
    private void endGame(int winner) {
        if (finished) {
            return;
        }
        finished = true;
        Message result = gameOverMessage(winner);
        broadcast(result);
        server.log("게임 종료" + (versus ? " (승자 슬롯: " + winner + ")" : ""));
        // GAME_OVER의 참가자 칸(닉네임:만족도:판매:골드:손님)을 ;로 이어 결과 파일에 기록
        StringBuilder rows = new StringBuilder();
        for (int i = 2; i < result.size(); i++) {
            rows.append(i > 2 ? ";" : "").append(result.get(i));
        }
        server.recordResult(versus, winner, rows.toString());
        closeRoom();
    }

    /** 카운트다운 중 상대 퇴장: GAME_OVER 없이 방 정리 후 대기실 복귀 (결과 없음) */
    private void cancelBeforeStart() {
        finished = true;
        server.log("카운트다운 중 퇴장으로 경기 취소");
        closeRoom();
    }

    /** 방 해제, 게임 루프 종료, 종료 후 작업(대기실 복귀) 실행 */
    private void closeRoom() {
        server.roomEnded(this);
        for (ClientHandler p : players) {
            p.leaveRoom(this);
        }
        loop.shutdownNow();
        if (onFinished != null) {
            onFinished.run();
        }
    }

    /** 만족도 -> 판매 수 순서 비교 (무승부 -1) */
    private static int compare(Store a, Store b) {
        int sa = Math.max(0, a.satisfaction());
        int sb = Math.max(0, b.satisfaction());
        if (sa != sb) {
            return sa > sb ? 0 : 1;
        }
        if (a.served() != b.served()) {
            return a.served() > b.served() ? 0 : 1;
        }
        return -1;
    }

    private Message gameOverMessage(int winner) {
        Object[] args = new Object[2 + players.size()];
        args[0] = winner;
        args[1] = players.size();
        for (int i = 0; i < players.size(); i++) {
            Store s = stores[i];
            args[2 + i] = players.get(i).nickname() + ":" + s.satisfaction() + ":" + s.served() + ":"
                    + s.gold() + ":" + s.visited();
        }
        return new Message(MessageType.GAME_OVER, args);
    }

    /** 게임 중 퇴장 (수신 스레드 호출용, 처리는 게임 루프 스레드에 넘김) */
    void onPlayerLeft(ClientHandler h) {
        int idx = players.indexOf(h);
        if (idx < 0) {
            return;
        }
        connected[idx].set(false);
        try {
            loop.execute(() -> handleLeft(idx));
        } catch (RejectedExecutionException ignored) {
        }
    }

    /** 전원 퇴장: 즉시 정리, 카운트다운 중 상대 끊김: 결과 없이 경기 취소, 영업 중: 정지와 안내 후 3초 뒤 승리 */
    private void handleLeft(int leftSlot) {
        if (finished || closing) {
            return;
        }
        server.log("게임 중 퇴장: " + players.get(leftSlot).nickname());
        int remaining = -1;
        for (int i = 0; i < connected.length; i++) {
            if (connected[i].get()) {
                remaining = i;
            }
        }
        if (remaining < 0) {
            endGame(versus ? -1 : -2);
            return;
        }
        if (!started) {
            cancelBeforeStart();
            return;
        }
        closing = true;
        if (pausedAt < 0) {
            pausedAt = System.currentTimeMillis();
        }
        final int winner = remaining;
        sendTo(winner, new Message(MessageType.PAUSE, true));
        sendTo(winner, new Message(MessageType.TOAST, "상대 연결이 끊겼어요. 잠시 후 게임을 끝낼게요"));
        loop.schedule(() -> endGame(winner), LEFT_NOTICE_MS, TimeUnit.MILLISECONDS);
    }

    private void sendTo(int slot, Message m) {
        if (connected[slot].get()) {
            players.get(slot).send(m);
        }
    }

    private void broadcast(Message m) {
        for (int i = 0; i < players.size(); i++) {
            sendTo(i, m);
        }
    }
}
