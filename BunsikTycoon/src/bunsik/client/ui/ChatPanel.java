package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.common.ChatMessages;
import bunsik.common.Message;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.InputMethodEvent;
import java.awt.event.InputMethodListener;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import javax.swing.*;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

/** One conversation shared by the versus lobby and game on the same connection. */
public final class ChatPanel extends JPanel {
    private final JTextPane history = new JTextPane();
    private final JTextField input = new JTextField();
    private final Consumer<Message> sender;
    private final Runnable afterGameInput;
    private final Runnable beforeGameInput;
    private boolean editing, gameMode, enterArmed, composing;
    private static final Color BROWN = new Color(103, 69, 47), LINE = new Color(173, 159, 137);
    // 채팅창 바탕색: 살구색 (대기실 크림색 배경, 게임 화면의 어두운 바닥과 모두 구분)
    private static final Color PANEL = new Color(246, 214, 178);
    // 대화 기록 속 이모티콘 크기 (글자 높이 기준)
    private static final int HISTORY_ICON = 18;
    // 배경 불투명도: 대기실은 뒤 음식 그림이 비치게, 게임 화면은 거의 불투명
    private int alpha = 245;
    // 이모티콘 줄 (입력칸 옆 스마일 버튼으로 열고 닫음)
    private final JPanel choices = new JPanel(new GridLayout(1, Emoticons.values().length, 4, 0));
    // 접힌 채팅 바에 보여 줄 마지막 대화
    private String lastName = "", lastBody = "";

    public ChatPanel(Consumer<Message> sender, Runnable beforeGameInput, Runnable afterGameInput) {
        this.sender = sender;
        this.beforeGameInput = beforeGameInput;
        this.afterGameInput = afterGameInput;
        setLayout(new BorderLayout(4, 2));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(22, 10, 7, 10));
        // 채팅창 빈 곳 클릭이 뒤의 게임 화면으로 전달되어 입력이 끝나지 않도록 여기서 받음
        addMouseListener(new java.awt.event.MouseAdapter() { });
        history.setEditable(false);
        // 대화 기록을 눌러도 입력칸 포커스 유지 (연달아 입력용)
        history.setFocusable(false);
        history.setOpaque(false);
        history.setFont(Sprites.font(13, Font.PLAIN));
        history.setForeground(UiKit.INK);
        JScrollPane scroll = new JScrollPane(history);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        styleScrollBar(scroll.getVerticalScrollBar());
        add(scroll, BorderLayout.CENTER);
        JPanel controls = new JPanel(new BorderLayout(4, 3));
        controls.setOpaque(false);
        choices.setOpaque(false);
        choices.setVisible(false);
        for (Emoticons emoticon : Emoticons.values()) {
            JButton button = roundButton(scaled(emoticon.icon(), 20));
            button.setText(emoticon.icon() == null ? emoticon.code : "");
            button.setToolTipText(emoticon.label + " " + emoticon.code);
            button.setFocusable(false);
            button.addActionListener(e -> insertEmoticon(emoticon));
            choices.add(button);
        }
        controls.add(choices, BorderLayout.NORTH);
        UiKit.style(input);
        input.setFont(Sprites.font(13, Font.PLAIN));
        input.setBackground(Color.WHITE);
        input.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(LINE, 2),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        JPanel inputRow = new JPanel(new BorderLayout(4, 0));
        inputRow.setOpaque(false);
        inputRow.add(input, BorderLayout.CENTER);
        JButton picker = roundButton(scaled(Emoticons.SMILE.icon(), 18));
        picker.setText(Emoticons.SMILE.icon() == null ? ":)" : "");
        picker.setToolTipText("이모티콘");
        picker.setFocusable(false);
        picker.setPreferredSize(new Dimension(30, 26));
        picker.addActionListener(e -> showChoices(!choices.isVisible()));
        inputRow.add(picker, BorderLayout.EAST);
        controls.add(inputRow, BorderLayout.SOUTH);
        add(controls, BorderLayout.SOUTH);
        input.addActionListener(e -> submit());
        input.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (gameMode && !editing) {
                    beforeGameInput.run();
                    editing = true;
                    enterArmed = true;
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (gameMode && editing) editing = false;
            }
        });
        input.addKeyListener(new KeyAdapter() {
            @Override public void keyReleased(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) enterArmed = true;
            }
        });
        input.addInputMethodListener(new InputMethodListener() {
            @Override public void inputMethodTextChanged(InputMethodEvent e) {
                composing = e.getText() != null && e.getCommittedCharacterCount() < e.getText().getEndIndex();
            }
            @Override public void caretPositionChanged(InputMethodEvent e) { }
        });
        input.getInputMap().put(KeyStroke.getKeyStroke("ESCAPE"), "chat-cancel");
        input.getActionMap().put("chat-cancel", new AbstractAction() {
            @Override public void actionPerformed(java.awt.event.ActionEvent e) { cancel(); }
        });
    }

    /** 대기실은 반투명, 게임 화면은 거의 불투명 배경 */
    public void setTranslucent(boolean value) {
        alpha = value ? 175 : 245;
        repaint();
    }

    @Override protected void paintComponent(Graphics graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        Sprites.quality(g);
        Sprites.rounded(g, 1, 1, getWidth() - 3, getHeight() - 3, 12,
                new Color(PANEL.getRed(), PANEL.getGreen(), PANEL.getBlue(), alpha), BROWN);
        Sprites.center(g, "채팅", getWidth() / 2, 18, 12, BROWN);
        g.dispose();
    }

    /** 접힌 채팅 바에 마지막 대화 한 줄 그리기 (이모티콘 코드는 그림, maxX를 넘으면 생략) */
    public void paintPreview(Graphics2D g, int x, int y, int maxX) {
        if (lastName.isEmpty()) return;
        g.setFont(Sprites.font(12, Font.PLAIN));
        g.setColor(UiKit.INK);
        g.drawString(lastName, x, y);
        x += g.getFontMetrics().stringWidth(lastName);
        Matcher matcher = Emoticons.codes(lastBody);
        int previous = 0;
        while (matcher.find() && x < maxX) {
            String part = lastBody.substring(previous, matcher.start());
            g.drawString(part, x, y);
            x += g.getFontMetrics().stringWidth(part);
            Emoticons emoticon = Emoticons.byCode(matcher.group());
            if (emoticon == null || emoticon.icon() == null) {
                g.drawString(matcher.group(), x, y);
                x += g.getFontMetrics().stringWidth(matcher.group());
            } else {
                g.drawImage(emoticon.icon().getImage(), x, y - 12, 15, 15, null);
                x += 17;
            }
            previous = matcher.end();
        }
        if (x < maxX) g.drawString(lastBody.substring(previous), x, y);
    }

    private void showChoices(boolean visible) {
        choices.setVisible(visible);
        revalidate();
        repaint();
    }

    // 화살표 없는 얇은 갈색 스크롤바
    private static void styleScrollBar(JScrollBar bar) {
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(8, 0));
        bar.setUI(new BasicScrollBarUI() {
            @Override protected JButton createDecreaseButton(int orientation) { return hiddenButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return hiddenButton(); }
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(new Color(LINE.getRed(), LINE.getGreen(), LINE.getBlue(), 90));
                g.fillRoundRect(r.x + 2, r.y, 4, r.height, 4, 4);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                if (r.isEmpty()) return;
                g.setColor(BROWN);
                g.fillRoundRect(r.x, r.y, 8, r.height, 8, 8);
            }
        });
    }

    private static JButton hiddenButton() {
        JButton button = new JButton();
        button.setPreferredSize(new Dimension(0, 0));
        return button;
    }

    // 흰 바탕 둥근 이모티콘 버튼 (마우스를 올리면 연한 노랑)
    private static JButton roundButton(Icon icon) {
        JButton button = new JButton(icon) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                Sprites.quality(g);
                Sprites.rounded(g, 0, 0, getWidth() - 1, getHeight() - 1, 8,
                        getModel().isRollover() ? new Color(255, 236, 190) : Color.WHITE, LINE);
                g.dispose();
                super.paintComponent(graphics);
            }
        };
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(32, 28));
        return button;
    }

    private static ImageIcon scaled(ImageIcon icon, int size) {
        return icon == null ? null : new ImageIcon(icon.getImage().getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }

    public void setGameMode(boolean value) {
        gameMode = value;
        editing = !value;
        enterArmed = !value;
        input.setText("");
        input.setEnabled(true);
    }

    public boolean isEditing() { return editing; }
    public JTextField input() { return input; }
    public String history() { return history.getText(); }

    public void beginGameInput() {
        if (editing || !gameMode) return;
        editing = true;
        enterArmed = false; // The key that opened chat must be released before it can send.
        input.requestFocusInWindow();
    }

    public void enterReleased() { enterArmed = true; }

    private void submit() {
        if (!editing || composing || (gameMode && !enterArmed)) return;
        if (Emoticons.hasUnsupportedCode(input.getText())) return;
        try {
            Message request = ChatMessages.request(input.getText());
            sender.accept(request);
            // 보낸 뒤에도 입력칸 유지, 게임 화면 클릭이나 ESC로만 게임 조작 복귀
            input.setText("");
        } catch (IllegalArgumentException ignored) {
            // Keep invalid text available for editing. The protocol rejects blank/overlong text.
        }
    }

    /** 이모티콘 버튼: 입력칸의 커서 위치에 코드만 넣고, 전송은 Enter로 글자와 함께 (이모티콘 줄은 스마일 버튼으로만 닫음) */
    private void insertEmoticon(Emoticons emoticon) {
        if (gameMode && !editing) {
            beforeGameInput.run();
            editing = true;
        }
        // 마우스로 고른 경우라 Enter를 막아 둘 이유가 없음
        enterArmed = true;
        input.replaceSelection(emoticon.code);
        input.requestFocusInWindow();
    }

    /** 게임 화면 클릭: 쓰던 글자는 남기고 게임 조작으로 복귀 */
    public void leaveGameInput() {
        if (gameMode && editing) finish();
    }

    public void cancel() {
        input.setText("");
        if (gameMode && editing) finish();
    }

    private void finish() {
        editing = false;
        enterArmed = false;
        afterGameInput.run();
    }

    public void append(Message message) {
        JScrollBar bar = ((JScrollPane) history.getParent().getParent()).getVerticalScrollBar();
        boolean atBottom = bar.getValue() + bar.getVisibleAmount() >= bar.getMaximum() - 8;
        String display = ChatMessages.display(message);
        int prefixEnd = message.get(1).length() + 3;
        lastName = display.substring(0, prefixEnd);
        lastBody = display.substring(prefixEnd);
        StyledDocument document = history.getStyledDocument();
        try {
            // 줄바꿈은 대화 사이에만 (마지막 대화 아래에 빈 줄을 남기지 않음)
            if (document.getLength() > 0) document.insertString(document.getLength(), "\n", null);
            document.insertString(document.getLength(), display.substring(0, prefixEnd), null);
            String body = display.substring(prefixEnd);
            Matcher matcher = Emoticons.codes(body);
            int previous = 0;
            while (matcher.find()) {
                document.insertString(document.getLength(), body.substring(previous, matcher.start()), null);
                Emoticons emoticon = Emoticons.byCode(matcher.group());
                ImageIcon icon = emoticon == null ? null : scaled(emoticon.icon(), HISTORY_ICON);
                if (icon == null) document.insertString(document.getLength(), matcher.group(), null);
                else {
                    // 그림 칸의 기준선을 아래쪽에 두어 글자와 세로 가운데 맞춤
                    JLabel image = new JLabel(icon);
                    image.setAlignmentY(0.78f);
                    SimpleAttributeSet attributes = new SimpleAttributeSet();
                    StyleConstants.setComponent(attributes, image);
                    document.insertString(document.getLength(), "\uFFFC", attributes);
                }
                previous = matcher.end();
            }
            document.insertString(document.getLength(), body.substring(previous), null);
        } catch (BadLocationException e) {
            throw new IllegalStateException("Cannot append chat", e);
        }
        if (atBottom) SwingUtilities.invokeLater(() -> bar.setValue(bar.getMaximum()));
    }

    public void clear() {
        history.setText("");
        lastName = "";
        lastBody = "";
        showChoices(false);
        input.setText("");
        editing = !gameMode;
    }
}
