package bunsik.server;

import bunsik.client.render.Sprites;
import bunsik.client.ui.UiKit;
import bunsik.common.AppConfig;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/** 서버 관리자 창 (게임 화면과 같은 색상, 글꼴, 버튼 사용, 로그 영역만 읽기 쉬운 기본 글꼴) */
public final class ServerFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int FALLBACK_PORT = 9999;
    private static final int WIDTH = 640, HEIGHT = 584;
    private static final Color BROWN = new Color(103, 69, 47);
    private static final Color LINE = new Color(173, 159, 137);
    private static final Color SIGN_LINE = new Color(168, 41, 27);
    private static final Color RUNNING = new Color(76, 145, 74);
    private static final Color WAITING = new Color(180, 166, 143);

    private final JTextField portField = new JTextField(String.valueOf(defaultPort()));
    private final JButton startButton = UiKit.button("서버 시작", Sprites.RED, this::startServer);
    private final JTextArea logArea = new JTextArea();
    private final JTextField commandField = new JTextField();
    private final ServerLogger logger = new ServerLogger(this);
    // 창을 띄울 때 한 번만 확인하는 다른 노트북용 주소
    private final String address = serverAddress();
    private GameServer server;
    // 상태 표시 문구 (화면 스레드에서만 변경)
    private String status = "대기 중";

    public ServerFrame() {
        super("도전! 분식왕 - 서버");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeServer();
            }
        });

        JPanel root = new JPanel(null) {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                paintBackground((Graphics2D) graphics.create());
            }
        };
        root.setPreferredSize(new Dimension(WIDTH, HEIGHT));

        styleField(portField);
        portField.setBounds(88, 120, 90, 32);
        startButton.setBounds(192, 116, 140, 40);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));
        logArea.setBackground(Color.WHITE);
        JScrollPane scroll = new JScrollPane(logArea);
        scroll.setBorder(BorderFactory.createLineBorder(LINE, 2));
        scroll.setBounds(36, 206, 568, 222);

        // 관리자 명령칸 (status, help, quit)
        styleField(commandField);
        commandField.setBounds(134, 450, 470, 32);

        root.add(portField);
        root.add(startButton);
        root.add(scroll);
        root.add(commandField);
        setContentPane(root);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);

        portField.addActionListener(e -> startServer());
        commandField.addActionListener(e -> runCommand());
    }

    /** 차양, 간판, 카드, 상태 표시, IP 카드 그리기 (입력칸과 로그는 컴포넌트가 그림) */
    private void paintBackground(Graphics2D g) {
        Sprites.quality(g);
        Sprites.background(g, WIDTH, HEIGHT);
        Sprites.awning(g, WIDTH, 34);
        Sprites.rounded(g, 22, 44, WIDTH - 44, 54, 12, Sprites.YELLOW, SIGN_LINE);
        Sprites.center(g, "도전! 분식왕 서버", WIDTH / 2, 80, 28, Sprites.RED);

        Sprites.rounded(g, 22, 108, WIDTH - 44, 56, 12, UiKit.CREAM, LINE);
        Sprites.text(g, "포트", 40, 143, 16, UiKit.INK);
        Sprites.rounded(g, WIDTH - 182, 120, 140, 32, 16, server != null ? RUNNING : WAITING, null);
        Sprites.center(g, status, WIDTH - 112, 142, 15, Color.WHITE);

        Sprites.rounded(g, 22, 174, WIDTH - 44, 266, 12, UiKit.CREAM, LINE);
        Sprites.text(g, "서버 기록", 40, 198, 15, BROWN);
        Sprites.text(g, "명령 (help)", 30, 471, 15, BROWN);

        Sprites.rounded(g, 22, 494, WIDTH - 44, 70, 12, Sprites.YELLOW, SIGN_LINE);
        Sprites.text(g, "다른 노트북에서 입력할 서버 IP", 44, 524, 15, BROWN);
        Sprites.text(g, address, 44, 553, 26, Sprites.RED);
        g.dispose();
    }

    /** 관리자 명령 처리 (quit는 창 닫기와 같은 종료 경로) */
    private void runCommand() {
        String command = commandField.getText().trim();
        commandField.setText("");
        if (command.isEmpty()) {
            return;
        }
        log("> " + command);
        if (command.equals("quit")) {
            closeServer();
        } else if (server == null) {
            log("서버를 먼저 시작해 주세요");
        } else {
            for (String line : server.command(command).split("\n")) {
                log(line);
            }
        }
    }

    /** 접속자에게 안내 후 서버와 창 종료 */
    private void closeServer() {
        if (server != null) {
            server.shutdown();
        }
        dispose();
        System.exit(0);
    }

    private void startServer() {
        if (server != null) {
            return;
        }
        int port;
        try {
            port = Integer.parseInt(portField.getText().trim());
        } catch (NumberFormatException e) {
            log("포트는 숫자로 입력");
            return;
        }
        try {
            server = new GameServer(this, port);
            server.start();
        } catch (IOException e) {
            server = null;
            log("서버 시작 실패: 포트 " + port + " 사용 중 여부 확인 (" + e.getMessage() + ")");
            return;
        }
        startButton.setEnabled(false);
        portField.setEnabled(false);
        startButton.setText("실행 중");
        status = "접속자 0명";
        repaint();
    }

    /** 로그 한 줄 기록 (관리자 창 + 파일, 시간 표시는 ServerLogger) */
    public void log(String text) {
        logger.log(text);
    }

    public ServerLogger logger() {
        return logger;
    }

    /** 시간이 붙은 완성된 한 줄을 로그 영역에 추가 (화면 스레드로 전달) */
    void appendLine(String line) {
        SwingUtilities.invokeLater(() -> {
            logArea.append(line + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    /** 접속자 수 표시 갱신 (화면 스레드로 전달) */
    public void setClientCount(int count) {
        SwingUtilities.invokeLater(() -> {
            status = "접속자 " + count + "명";
            repaint();
        });
    }

    private static void styleField(JTextField field) {
        UiKit.style(field);
        field.setBackground(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE, 2),
                BorderFactory.createEmptyBorder(3, 10, 3, 10)));
    }

    /** config.properties의 서버 포트 (읽기 실패 시 9999) */
    private static int defaultPort() {
        try {
            return AppConfig.load().serverPort();
        } catch (IOException | IllegalArgumentException e) {
            return FALLBACK_PORT;
        }
    }

    /** 사용 중인 네트워크 어댑터의 IPv4 주소 중 다른 노트북이 접속할 주소 1개 */
    private static String serverAddress() {
        List<Adapter> adapters = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (addr instanceof Inet4Address) {
                        adapters.add(new Adapter(ni.getName(), ni.getDisplayName(), addr.getHostAddress()));
                    }
                }
            }
        } catch (IOException e) {
            return "확인 실패";
        }
        return pickAddress(adapters);
    }

    /** 어댑터 이름과 주소 (주소 선택 기준 검사용) */
    record Adapter(String name, String displayName, String ip) {
    }

    /**
     * 주소 선택 기준: 169.254.x.x(주소를 받지 못한 어댑터)와 가상 어댑터 제외, 무선 어댑터 우선, 없으면 첫 주소.
     * 실제 주소가 여러 개(무선과 유선 동시 연결 등)여도 1개만 표시
     */
    static String pickAddress(List<Adapter> adapters) {
        String first = null;
        for (Adapter a : adapters) {
            if (a.ip().startsWith("169.254.") || isVirtual(a)) {
                continue;
            }
            if (isWireless(a)) {
                return a.ip();
            }
            if (first == null) {
                first = a.ip();
            }
        }
        return first != null ? first : "네트워크 연결 없음";
    }

    private static boolean isWireless(Adapter a) {
        String text = (a.name() + " " + a.displayName()).toLowerCase(Locale.ROOT);
        return text.contains("wlan") || text.contains("wi-fi") || text.contains("wireless");
    }

    // 가상 머신, Docker, VPN 등이 만든 어댑터 (다른 노트북에서 접속할 수 없는 주소)
    private static boolean isVirtual(Adapter a) {
        String text = (a.name() + " " + a.displayName()).toLowerCase(Locale.ROOT);
        for (String word : new String[]{"virtual", "vmware", "vethernet", "hyper-v", "docker", "vpn", "tap-", "loopback"}) {
            if (text.contains(word)) {
                return true;
            }
        }
        return false;
    }
}
