package bunsik.client.ui;

import bunsik.client.NetworkClient;
import bunsik.client.RecordBook;
import bunsik.client.SoundPlayer;
import bunsik.client.SoundPlayer.Sfx;
import bunsik.common.*;
import bunsik.common.Menu;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

// 서버 메시지에 따라 시작 화면, 대기실, 게임, 결과 화면을 전환한다.
public final class GameFrame extends JFrame {
    private final TitlePanel title;
    private final GamePanel game;
    private final ResultPanel result;
    private final LobbyPanel lobby;
    private final ChatPanel chat;
    private NetworkClient network;
    private int slot,myId,session;
    private enum Phase { IDLE, CONNECTING, LOBBY, COUNTDOWN, PLAYING, ENDING, RESULT }

    private Phase phase = Phase.IDLE;
    private boolean preview, countdownFinished, hasState;
    private final Timer startTimeout = new Timer(10000, e -> showTitle("서버의 게임 시작 응답을 받지 못했습니다."));
    private final Timer readyTimeout = new Timer(10000, e -> showTitle("서버의 준비 상태 응답을 받지 못했습니다."));
    // 결과 화면 배경 음악이 무음에서 설정 음량까지 커지는 시간
    private static final long RESULT_BGM_FADE_MS = 3000;
    private int playerCount;
    private boolean paused;
    // 내 식당의 최신 STORE_INFO (상점 단계, 이동 속도 강화), 새 경기마다 초기화
    private StoreInfo info;
    // 처음 B키를 누를 때 생성
    private ShopPanel shop;
    private JDialog activeDialog;
    // 2P 영업 중 상대가 나가서 서버가 멈춘 경우 (경쟁에서는 상대 끊김일 때만 PAUSE가 옴), 기록의 상대 나감 표시용
    private boolean opponentLeft;
    private TitlePanel.Connection connection;
    public GameFrame(boolean preview) {
        super("도전! 분식왕");
        game=new GamePanel(this::send,this::confirmExit,this::showHelp);
        chat=new ChatPanel(this::sendChat,game::clearInput,()->game.requestFocusInWindow());
        game.bind("ENTER",false,()->{if(isVersus())game.openChat();});
        game.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released ENTER"),"chat-enter-release");
        game.getActionMap().put("chat-enter-release",new AbstractAction(){
            @Override public void actionPerformed(java.awt.event.ActionEvent e){chat.enterReleased();}
        });
        // 일시정지 요청은 혼자 하기 영업 중에만 보내고, 실제 정지는 서버의 PAUSE 응답으로 반영
        game.bind("P",false,()->{if(playerCount==1&&phase==Phase.PLAYING)send(new Message(MessageType.PAUSE,!paused));});
        // 골드 상점 열기와 닫기 (영업 중에만)
        game.bind("B",false,()->{if(phase==Phase.PLAYING)toggleShop();});
        // 상점이 열려 있을 때 숫자 키 1, 2, 3으로 이동 속도, 요리 속도, 테이블 강화
        for (UpgradeType type : UpgradeType.values()) {
            game.bind(String.valueOf(type.ordinal() + 1),false,()->{if(phase==Phase.PLAYING&&shop!=null&&shop.isVisible())shop.press(type);});
        }
        startTimeout.setRepeats(false);
        readyTimeout.setRepeats(false);
        title=new TitlePanel(this::connect,preview ? ()->preview("식당") : null,this::showHelp);
        result=new ResultPanel(this::retry,()->showTitle(""));
        lobby=new LobbyPanel(ready -> {
            if (phase != Phase.LOBBY || network == null) return;
            readyTimeout.restart();
            network.send(new Message(MessageType.READY, ready));
        },()->showTitle(""),this::showHelp);
        title.cornerButtons(this::showSound,()->{
            if(phase!=Phase.IDLE)return;
            if(title.nickname().isEmpty())title.reset("닉네임을 입력하면 그 사장님의 기록을 볼 수 있어요.");
            else showRecords(title.nickname(),false);
        });
        lobby.cornerButtons(this::showSound,()->{if(connection!=null)showRecords(connection.nickname(),true);});
        game.soundButton(this::showSound);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);setSize(1216,762);setMinimumSize(new Dimension(1216,762));
        setLocationRelativeTo(null);show(title);
        if (preview) {
            JMenuBar bar=new JMenuBar();JMenu menu=new JMenu("화면 미리보기");
            for(String screen:new String[]{"시작","식당","카운트다운","부엌","조리 중","요리 완료","결과","대기실","2P 식당"}){
                JMenuItem item=new JMenuItem(screen);item.addActionListener(e->preview(screen));menu.add(item);
            }
            bar.add(menu);setJMenuBar(bar);
        }
        addWindowListener(new WindowAdapter(){
            @Override public void windowDeactivated(WindowEvent e){game.clearInput();}
            @Override public void windowClosed(WindowEvent e){disconnect();}
        });
        if(preview)preview("식당");
    }
    // 이전 접속의 입력과 두 식당의 상태를 지운 뒤 새 게임에 접속한다.
    private void connect(TitlePanel.Connection settings) {
        if (phase != Phase.IDLE && phase != Phase.RESULT) return;
        disconnect();
        preview = false;
        phase = Phase.CONNECTING;
        setTitle("도전! 분식왕 · 게임 시작 대기");
        connection = settings;
        slot = 0;
        myId = -1;
        playerCount = 0;
        hasState = countdownFinished = false;
        game.countdown(0);
        updateInput();
        game.resetSessionInput();
        game.setState(StoreSnapshot.empty());
        game.opponent(null);
        game.setVersus(false);
        setPaused(false);
        game.names(settings.nickname(), "상대");
        game.notice("");
        title.status("서버 연결 중…");
        show(title);
        // 이전 연결에서 EDT에 남겨 둔 메시지와 종료 알림은 세션 번호로 걸러 낸다.
        int current = session;
        try {
            network = new NetworkClient(
                    m -> { if (session == current) onMessage(m); },
                    reason -> { if (session == current) showTitle(reason); });
            network.connect(settings.host(), settings.port(), AppConfig.load().connectTimeoutMs(),
                    settings.nickname(), settings.mode());
            startTimeout.restart();
        } catch (Exception e) {
            showTitle("설정 오류: " + e.getMessage());
        }
    }

    private void send(Message message) {
        if (!preview && network != null && phase == Phase.PLAYING) {
            network.send(message);
        }
    }

    // 2P 채팅은 게임 조작이 막힌 대기실과 카운트다운 중에도 보낼 수 있다.
    private void sendChat(Message message) {
        if (!preview && network != null && isVersus()
                && (phase == Phase.LOBBY || phase == Phase.COUNTDOWN
                    || phase == Phase.PLAYING || phase == Phase.ENDING)) network.send(message);
    }

    private void updateInput() {
        game.setBlocked(phase != Phase.PLAYING || paused || activeDialog != null);
        if (shop != null && phase != Phase.PLAYING) shop.setVisible(false);
    }

    private void showHelp() {
        openDialog(GameDialog.help(this));
    }

    private void showSound() {
        openDialog(new SoundDialog(this, this::repaint));
    }

    private void showRecords(String nickname, boolean versus) {
        openDialog(new RecordsDialog(this, nickname, versus));
    }

    /** 안내창을 열고 닫힐 때까지 게임 입력 차단 (한 번에 하나만) */
    private void openDialog(JDialog dialog) {
        if (activeDialog != null) {
            dialog.dispose();
            return;
        }
        boolean onGame = getContentPane() == game;
        if (onGame) game.setDialogOpen(true);
        activeDialog = dialog;
        updateInput();
        try {activeDialog.setVisible(true);}
        finally {
            activeDialog = null;
            if (onGame) game.setDialogOpen(false);
            updateInput();
            // 창이 열린 동안 결과 화면으로 넘어갔다면 게임에 포커스를 돌려주지 않는다.
            if (getContentPane() == game) game.requestFocusInWindow();
        }
    }

    private void confirmExit() {
        if (activeDialog != null || getContentPane() != game) return;
        // 진행 중인 1P 게임만 잠시 멈춘다. 2P에서는 상대가 계속 플레이한다.
        boolean pauseForDialog = !preview && playerCount == 1 && phase == Phase.PLAYING && !paused;
        // 1P는 나가기 확인 창이 떠 있는 동안 음소거, 계속하기나 나가기로 창이 닫히면 되돌림
        boolean silence = playerCount == 1;
        if (silence) SoundPlayer.setSilenced(true);
        game.setDialogOpen(true);
        if (pauseForDialog) send(new Message(MessageType.PAUSE,true));
        GameDialog exit = GameDialog.exit(this);
        activeDialog = exit;
        updateInput();
        boolean leave;
        try {exit.setVisible(true);leave=exit.exitSelected();}
        finally {
            activeDialog = null;
            game.setDialogOpen(false);
            if (silence) SoundPlayer.setSilenced(false);
            // 이 확인창 때문에 멈춘 경우에만 재개해 기존 일시정지를 유지한다.
            if (pauseForDialog && phase == Phase.PLAYING) send(new Message(MessageType.PAUSE,false));
            updateInput();
        }
        if (leave && getContentPane() == game) showTitle("");
        else if (getContentPane() == game) game.requestFocusInWindow();
    }

    /** 상점 창 열기, 닫기 (창은 게임 화면 오른쪽 위에 표시) */
    private void toggleShop() {
        if (shop == null) shop = new ShopPanel(this, type -> send(new Message(MessageType.BUY, type.name())));
        if (shop.isVisible()) {
            shop.setVisible(false);
            return;
        }
        refreshShop();
        shop.setLocation(getX() + getWidth() - shop.getWidth() - 24, getY() + 110);
        shop.setVisible(true);
    }

    /** 골드는 STATE, 강화 단계는 STORE_INFO 기준으로 상점 버튼 갱신 */
    private void refreshShop() {
        if (shop == null || info == null) return;
        var state = game.state();
        shop.refresh(state.gold(), info.moveLevel(), info.cookLevel(), info.tableLevel());
    }

    private void setPaused(boolean value) {
        paused = value;
        game.setPaused(value);
    }

    // EDT에서 서버 메시지의 종류와 현재 진행 단계에 맞춰 화면을 갱신한다.
    private void onMessage(Message m) {
        if (phase == Phase.IDLE) return;
        try {
            switch (m.type()) {
                case WELCOME -> {
                    if (phase != Phase.CONNECTING) return;
                    myId = m.getInt(0);
                    if (myId < 1) throw new IllegalArgumentException("Invalid connection ID");
                    title.status("접속 확인 · 서버 응답을 기다립니다.");
                }
                case LOBBY -> {
                    if (!isVersus() || myId < 1
                            || (phase != Phase.CONNECTING && phase != Phase.LOBBY
                                    && phase != Phase.RESULT && phase != Phase.COUNTDOWN)) return;
                    lobby.update(m, myId);
                    if (!lobby.isAwaitingReady()) readyTimeout.stop();
                    // 카운트다운 중 LOBBY: 상대 퇴장으로 경기 취소, 대기실 복귀
                    if (phase == Phase.COUNTDOWN) {
                        startTimeout.stop();
                        setPaused(false);
                        openLobby();
                    } else if (phase == Phase.RESULT) {
                        result.setRetryEnabled(lobby.hasLocalPlayer());
                    } else if (phase == Phase.CONNECTING && lobby.hasLocalPlayer()) {
                        startTimeout.stop();
                        openLobby();
                    }
                }
                case START -> {
                    if (phase != (isVersus() ? Phase.LOBBY : Phase.CONNECTING) || myId < 1) return;
                    int nextSlot = m.getInt(0);
                    int count = m.getInt(1);
                    int expected = isVersus() ? 2 : 1;
                    if (count != expected || nextSlot < 0 || nextSlot >= count || m.size() != 4
                            || m.get(nextSlot + 2).isBlank() || (count == 2 && m.get(3 - nextSlot).isBlank())) {
                        throw new IllegalArgumentException("Invalid START");
                    }
                    slot = nextSlot;
                    playerCount = count;
                    readyTimeout.stop();
                    startTimeout.restart();
                    hasState = countdownFinished = false;
                    game.resetSessionInput();
                    game.setState(StoreSnapshot.empty());
                    game.opponent(null);
                    game.setVersus(count == 2);
                    if (count == 2) {
                        chat.setGameMode(true);
                        lobby.setChatPanel(null);
                        game.setChatPanel(chat);
                    }
                    setPaused(false);
                    info = null;
                    opponentLeft = false;
                    game.setMoveRate(1);
                    phase = Phase.COUNTDOWN;
                    setTitle("도전! 분식왕");
                    game.names(m.get(slot + 2), count == 2 ? m.get(3 - slot) : "상대");
                    game.countdown(3);
                    game.notice("");
                    updateInput();
                    showGame();
                }
                case COUNTDOWN -> {
                    if (phase != Phase.COUNTDOWN) return;
                    int count = m.getInt(0);
                    if (count < 0 || count > 3) throw new IllegalArgumentException("Invalid countdown");
                    if (countdownFinished) return;
                    countdownFinished = count == 0;
                    if (count > 0) SoundPlayer.play(Sfx.COUNTDOWN);
                    game.countdown(count);
                    game.notice(countdownFinished && !hasState ? "서버 상태를 기다립니다." : "");
                    beginIfReady();
                }
                case STATE -> {
                    if (phase != Phase.COUNTDOWN && phase != Phase.PLAYING && phase != Phase.ENDING) return;
                    var state = StoreSnapshot.fromMessage(m);
                    // 2P에서는 슬롯으로 두 식당을 구분하고 내 식당의 STATE로만 시작 여부를 판단한다.
                    if (state.slot() != slot) {
                        if (playerCount == 2) game.opponent(state);
                        return;
                    }
                    game.setState(state);
                    hasState = true;
                    refreshShop();
                    beginIfReady();
                    if (phase == Phase.PLAYING && state.timeLeftMs() == 0) waitForResult();
                }
                case COOK_DONE -> {
                    Menu menu = Menu.valueOf(m.get(0));
                    if (phase == Phase.PLAYING) game.notice(menu.label + " 조리 완료! 조리대에서 집어 주세요.");
                }
                case TOAST -> {
                    if (phase != Phase.PLAYING) return;
                    String message = m.get(0);
                    if (!message.matches("\\d+번 테이블 주문: .+")) game.serverNotice(message);
                }
                case GAME_OVER -> {
                    if (phase != Phase.PLAYING && phase != Phase.ENDING) return;
                    if (m.getInt(1) != playerCount) throw new IllegalArgumentException("Invalid result count");
                    startTimeout.stop();
                    result.showResult(m, slot);
                    result.setNewRecord(saveRecord(m));
                    int winner = m.getInt(0);
                    // 1P 완료(-2), 2P 승리, 2P 패배를 다른 효과음으로 구분, 무승부(-1)는 소리 없음
                    if (winner == -2) SoundPlayer.play(Sfx.CLEAR);
                    else if (winner == slot) SoundPlayer.play(Sfx.WIN);
                    else if (winner >= 0) SoundPlayer.play(Sfx.LOSE);
                    phase = Phase.RESULT;
                    updateInput();
                    result.setRetryEnabled(!isVersus());
                    if (isVersus()) lobby.reset();
                    else disconnect();
                    show(result);
                }
                case REJECT -> { if (network != null) showTitle(m.get(0)); }
                case CHAT -> {
                    if (isVersus() && (phase == Phase.LOBBY || phase == Phase.COUNTDOWN
                            || phase == Phase.PLAYING || phase == Phase.ENDING)) chat.append(m);
                }
                case PAUSE -> {
                    if (phase != Phase.COUNTDOWN && phase != Phase.PLAYING && phase != Phase.ENDING) return;
                    setPaused(m.getBool(0));
                    if (isVersus() && m.getBool(0)) opponentLeft = true;
                    updateInput();
                }
                case STORE_INFO -> {
                    if (phase != Phase.COUNTDOWN && phase != Phase.PLAYING && phase != Phase.ENDING) return;
                    var next = StoreInfo.fromMessage(m);
                    if (next.slot() != slot) {
                        if (playerCount == 2) game.opponentInfo(next);
                        return;
                    }
                    info = next;
                    game.setInfo(next);
                    // 단계가 오르면 게임 배경 음악을 바꿈 (같은 곡이면 그대로 이어서 재생)
                    if (getContentPane() == game) SoundPlayer.bgm(gameBgm());
                    // 서버가 인정한 이동 속도 단계를 내 화면의 이동에도 같은 배율로 반영
                    game.setMoveRate(UpgradeType.moveSpeedRate(next.moveLevel()));
                    refreshShop();
                }
                case EFFECT -> {
                    if (phase != Phase.PLAYING) return;
                    var effect = EffectType.valueOf(m.get(0));
                    game.effect(effect, m.getInt(1));
                    // 벌점 0(골드 없음)도 폐기 소리는 냄, EFFECT 이름과 효과음 이름이 같음
                    SoundPlayer.play(Sfx.valueOf(effect.name()));
                }
                default -> { }
            }
        } catch (IllegalArgumentException e) {
            showTitle("서버 메시지 형식 오류: " + e.getMessage());
        }
    }

    /** GAME_OVER의 내 점수를 닉네임별 기록에 추가하고 신기록 여부 반환 */
    private boolean saveRecord(Message m) {
        if (connection == null) return false;
        String[] mine = m.get(slot + 2).split(":", -1);
        int winner = m.getInt(0);
        boolean versus = playerCount == 2;
        char outcome = !versus ? '-' : winner == -1 ? 'D' : winner == slot ? 'W' : 'L';
        String opponent = versus ? m.get(3 - slot).split(":", -1)[0] : "";
        return RecordBook.of(connection.nickname()).add(new RecordBook.Entry(System.currentTimeMillis(), versus,
                Integer.parseInt(mine[1]), Integer.parseInt(mine[2]), Integer.parseInt(mine[3]), Integer.parseInt(mine[4]),
                outcome, opponent, versus && opponentLeft));
    }

    // 카운트다운이 끝나고 내 식당의 첫 STATE까지 받아야 조작할 수 있다.
    private void beginIfReady() {
        if (phase != Phase.COUNTDOWN || !countdownFinished || !hasState) return;
        startTimeout.stop();
        if (game.state().timeLeftMs() == 0) {
            waitForResult();
            return;
        }
        phase = Phase.PLAYING;
        game.notice("");
        updateInput();
    }

    // 시간이 0이 되면 입력을 막고 서버가 보낸 GAME_OVER로 결과를 표시한다.
    private void waitForResult() {
        phase = Phase.ENDING;
        game.notice("서버의 영업 종료 결과를 기다립니다.");
        updateInput();
    }

    private boolean isVersus() {
        return connection != null && "VERSUS".equals(connection.mode());
    }

    // 1P는 다시 접속하고 2P는 기존 연결로 대기실에 돌아간다.
    private void retry() {
        if (preview) {
            preview("식당");
        } else if (phase == Phase.RESULT) {
            if (!isVersus()) connect(connection);
            else if (lobby.hasLocalPlayer()) openLobby();
        }
    }

    // 같은 채팅 패널을 대기실로 옮겨 이전 대화를 유지한다.
    private void openLobby() {
        phase = Phase.LOBBY;
        game.setChatPanel(null);
        chat.setGameMode(false);
        lobby.setChatPanel(chat);
        setTitle("도전! 분식왕 · 경쟁 대기실");
        show(lobby);
        SwingUtilities.invokeLater(() -> { if (phase == Phase.LOBBY) chat.input().requestFocusInWindow(); });
    }

    private void show(JPanel panel){
        if (panel != game && activeDialog != null) activeDialog.dispose();
        // 결과 화면은 승패 효과음이 먼저 들리도록 배경 음악을 무음에서 서서히 키움
        if (panel == result) SoundPlayer.bgm(SoundPlayer.Bgm.RESULT, RESULT_BGM_FADE_MS);
        else SoundPlayer.bgm(panel == game ? gameBgm() : panel == lobby ? SoundPlayer.Bgm.LOBBY : SoundPlayer.Bgm.TITLE);
        setContentPane(panel);revalidate();repaint();
    }
    private SoundPlayer.Bgm gameBgm() {
        int stage = info == null ? 1 : info.stage();
        return stage >= 3 ? SoundPlayer.Bgm.STAGE3 : stage == 2 ? SoundPlayer.Bgm.STAGE2 : SoundPlayer.Bgm.STAGE1;
    }
    private void showGame(){show(game);game.requestFocusInWindow();}
    private void showTitle(String reason) {
        disconnect();
        preview = false;
        phase = Phase.IDLE;
        setTitle("도전! 분식왕");
        updateInput();
        title.reset(reason);
        show(title);
    }

    // 이전 접속의 알림을 무시하도록 세션 번호를 바꾸고 대기실과 채팅을 비운다.
    private void disconnect() {
        if (activeDialog != null) activeDialog.dispose();
        session++;
        startTimeout.stop();
        readyTimeout.stop();
        lobby.reset();
        game.setChatPanel(null);
        lobby.setChatPanel(null);
        chat.clear();
        if (network != null) {
            network.leave();
            network = null;
        }
    }

    private void preview(String screen) {
        disconnect();phase=Phase.IDLE;preview=true;setTitle("도전! 분식왕 · 화면 미리보기");slot=0;game.names("주흔","차민");game.opponent(null);game.resetSessionInput();game.setVersus(screen.equals("2P 식당"));
        if(screen.equals("시작")){title.reset("화면 미리보기 · 실제 접속은 서버 실행 후 모드를 선택하세요.");show(title);return;}
        if(screen.equals("결과")){result.showResult(new Message(MessageType.GAME_OVER,-2,1,"주흔:84:21:742:25"),0);result.setRetryEnabled(true);show(result);return;}
        if(screen.equals("대기실")){lobby.update(new Message(MessageType.LOBBY,"1:주흔:true","2:차민:false"),1);chat.setGameMode(false);lobby.setChatPanel(chat);show(lobby);return;}
        if(screen.equals("2P 식당")){chat.setGameMode(true);game.setChatPanel(chat);}
        var tables=java.util.List.of(new StoreSnapshot.TableView(TableState.WAITING_FOOD,Menu.TTEOKBOKKI,520,0,3),
            new StoreSnapshot.TableView(TableState.EATING,Menu.GIMBAP,-1,0,8),
            new StoreSnapshot.TableView(TableState.DIRTY,null,-1,41,0),
            new StoreSnapshot.TableView(TableState.WAITING_ORDER,null,820,0,13));
        StoreSnapshot state=new StoreSnapshot(0,128000,214,7,6,84,238,253,false,Menu.TTEOKBOKKI,null,0,0,tables,
            java.util.List.of(new StoreSnapshot.CustomerView(900,5),new StoreSnapshot.CustomerView(250,16)));
        game.setState(state);showGame();game.countdown(0);updateInput();game.notice("화면 미리보기 · 상단 메뉴에서 조리 상태 선택");
        // 미리보기 손님 유형과 콤보: 1번 테이블 VIP, 대기줄 첫 손님 느긋한 손님, 3콤보
        var n=CustomerType.NORMAL;
        game.setInfo(new StoreInfo(0,2,java.util.List.of(CustomerType.VIP,n,n,n),java.util.List.of(CustomerType.RELAXED,n),0,0,0,3));
        if(screen.equals("2P 식당"))game.opponentInfo(new StoreInfo(1,2,java.util.List.of(n,n,CustomerType.VIP,n),java.util.List.of(n),0,0,0,0));
        if(screen.equals("카운트다운")){game.setState(StoreSnapshot.empty());game.countdown(3);game.setBlocked(true);}
        if(screen.equals("2P 식당"))game.opponent(new StoreSnapshot(1,128000,180,6,5,79,430,265,false,null,null,0,0,tables,java.util.List.of(new StoreSnapshot.CustomerView(450,3))));
        if(screen.equals("부엌")||screen.equals("조리 중")||screen.equals("요리 완료")){
            var stations = switch (screen) {
                case "조리 중" -> java.util.Map.of(Menu.TTEOKBOKKI, 1600L, Menu.SUNDAE, 2800L);
                case "요리 완료" -> java.util.Map.of(Menu.TTEOKBOKKI, 0L, Menu.SUNDAE, 2800L);
                default -> java.util.Map.<Menu, Long>of();
            };
            game.setState(new StoreSnapshot(state.slot(), state.timeLeftMs(), state.gold(), state.servedCustomers(),
                    state.sales(), state.satisfaction(), state.chefX(), state.chefY(), state.facingLeft(),
                    java.util.List.of(new StoreSnapshot.Hand(Menu.TTEOKBOKKI, false), StoreSnapshot.Hand.DISH),
                    stations, state.tables(), state.queue()));
        }
    }
}
