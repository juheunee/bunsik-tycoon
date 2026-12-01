package bunsik.server;

import bunsik.common.AppConfig;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 서버 관리자 창 */
public final class ServerFrame extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final int FALLBACK_PORT = 9999;

    private final JTextField portField = new JTextField(String.valueOf(defaultPort()), 6);
    private final JButton startButton = new JButton("서버 시작");
    private final JLabel countLabel = new JLabel("접속자 0명");
    private final JTextArea logArea = new JTextArea();
    private final JTextField commandField = new JTextField();
    private final ServerLogger logger = new ServerLogger(this);
    private GameServer server;

    public ServerFrame() {
        super("도전! 분식왕 - 서버");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                closeServer();
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        top.add(new JLabel("포트"));
        top.add(portField);
        top.add(startButton);
        top.add(countLabel);

        logArea.setEditable(false);
        logArea.setLineWrap(true);
        logArea.setFont(new Font(Font.DIALOG, Font.PLAIN, 13));

        JLabel ipLabel = new JLabel("다른 노트북에서 입력할 IP: " + String.join(", ", localAddresses()));
        ipLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 8, 10));

        // 관리자 명령칸 (status, help, quit), IP 안내 위
        JPanel commandPanel = new JPanel(new BorderLayout(6, 0));
        commandPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 0, 10));
        commandPanel.add(new JLabel("명령 (help)"), BorderLayout.WEST);
        commandPanel.add(commandField, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(commandPanel, BorderLayout.NORTH);
        bottom.add(ipLabel, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(logArea), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setSize(620, 480);
        setLocationRelativeTo(null);

        startButton.addActionListener(e -> startServer());
        portField.addActionListener(e -> startServer());
        commandField.addActionListener(e -> runCommand());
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

    /** 접속자 수 표시 갱신 */
    public void setClientCount(int count) {
        SwingUtilities.invokeLater(() -> countLabel.setText("접속자 " + count + "명"));
    }

    /** config.properties의 서버 포트 (읽기 실패 시 9999) */
    private static int defaultPort() {
        try {
            return AppConfig.load().serverPort();
        } catch (IOException | IllegalArgumentException e) {
            return FALLBACK_PORT;
        }
    }

    private static List<String> localAddresses() {
        List<String> result = new ArrayList<>();
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (!ni.isUp() || ni.isLoopback() || ni.isVirtual()) {
                    continue;
                }
                for (InetAddress addr : Collections.list(ni.getInetAddresses())) {
                    if (addr instanceof Inet4Address) {
                        result.add(addr.getHostAddress());
                    }
                }
            }
        } catch (IOException e) {
            result.add("확인 실패");
        }
        if (result.isEmpty()) {
            result.add("네트워크 연결 없음");
        }
        return result;
    }
}