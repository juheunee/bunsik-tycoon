package bunsik.client.ui;

import bunsik.client.RecordBook;
import bunsik.client.render.Sprites;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import javax.swing.*;

/** 개인 영업 기록 창: 1P, 2P 탭, 최고 기록 카드, 최근 10판 (최신순) */
final class RecordsDialog extends JDialog {
    private static final int W = 740, H = 570, ROW = 40, TABLE_Y = 264;
    private static final Color GOLD = new Color(214, 160, 20), BROWN = new Color(122, 83, 56);
    private final RecordBook book;
    private boolean versus;
    private List<RecordBook.Entry> recent = List.of();
    private Optional<RecordBook.Entry> best = Optional.empty();
    // 2P 전적 문구 (탭을 고를 때 한 번 계산)
    private String tally = "";
    private final JPanel rows;

    RecordsDialog(Window owner, String nickname, boolean versus) {
        super(owner, "영업 기록", ModalityType.APPLICATION_MODAL);
        this.book = RecordBook.of(nickname);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        JPanel content = new JPanel(null) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                Sprites.quality(g);
                paintFrame(g, nickname);
                g.dispose();
            }
        };
        content.setPreferredSize(new Dimension(W, H));
        setContentPane(content);
        JButton solo = tab("혼자 하기 (1P)", false), duo = tab("경쟁 하기 (2P)", true);
        solo.setBounds(24, 66, 160, 32);
        duo.setBounds(194, 66, 160, 32);
        content.add(solo);
        content.add(duo);
        rows = new JPanel(null) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                Sprites.quality(g);
                paintRows(g);
                g.dispose();
            }
        };
        rows.setBackground(UiKit.CREAM);
        JScrollPane scroll = new JScrollPane(rows, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(ROW / 2);
        scroll.setBounds(26, TABLE_Y, W - 52, ROW * 5);
        content.add(scroll);
        JButton close = UiKit.button("닫기", BROWN, this::dispose);
        close.setBounds(310, H - 50, 120, 38);
        content.add(close);
        getRootPane().setDefaultButton(close);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dispose(); }
        });
        select(versus);
        pack();
        setLocationRelativeTo(owner);
    }

    private JButton tab(String text, boolean versusTab) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create(); Sprites.quality(g);
                boolean on = versus == versusTab;
                Sprites.rounded(g, 1, 1, getWidth() - 3, getHeight() - 3, 12, on ? Sprites.RED : new Color(230, 215, 190), Sprites.INK);
                Sprites.center(g, getText(), getWidth() / 2, getHeight() / 2 + 5, 14, on ? Color.WHITE : Sprites.INK);
                g.dispose();
            }
        };
        b.setContentAreaFilled(false); b.setBorderPainted(false); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> select(versusTab));
        return b;
    }

    private void select(boolean versusTab) {
        versus = versusTab;
        List<RecordBook.Entry> all = book.list(versus);
        recent = all.subList(0, Math.min(RecordBook.RECENT, all.size()));
        best = RecordBook.best(all);
        tally = "전적 " + count(all, 'W') + "승 " + count(all, 'L') + "패 " + count(all, 'D') + "무";
        rows.setPreferredSize(new Dimension(W - 70, Math.max(1, recent.size()) * ROW));
        rows.revalidate();
        getContentPane().repaint();
    }

    // 열 가운데 x (창 기준). 마지막 열은 최고, 상대 나감 표시
    private int[] columns() {
        return versus ? new int[]{124, 236, 318, 412, 499, 580, 662} : new int[]{124, 262, 362, 462, 562, 662};
    }

    private String[] headers() {
        return versus ? new String[]{"날짜", "결과", "상대", "만족도", "판매", "골드", ""}
                : new String[]{"날짜", "만족도", "판매", "골드", "손님", ""};
    }

    private void paintFrame(Graphics2D g, String nickname) {
        g.setColor(new Color(75, 43, 27)); g.fillRect(0, 0, W, H);
        Sprites.rounded(g, 6, 6, W - 12, H - 12, 16, UiKit.CREAM, new Color(173, 159, 137));
        g.setColor(Sprites.RED); g.fillRoundRect(7, 7, W - 14, 50, 14, 14); g.fillRect(7, 36, W - 14, 21);
        Sprites.center(g, nickname + " 사장님의 영업 기록", W / 2, 41, 20, Color.WHITE);
        // 최고 기록 카드
        int cy = 112;
        Sprites.rounded(g, 24, cy, W - 48, 88, 12, new Color(255, 236, 160), GOLD);
        Sprites.pixelArt(g, TROPHY, 40, cy + 22, 4, false);
        if (best.isEmpty()) {
            Sprites.text(g, "아직 기록이 없어요. 영업을 마치면 여기에 남아요.", 96, cy + 50, 15, Sprites.INK);
        } else {
            var b = best.get();
            Sprites.text(g, "최고 기록", 96, cy + 30, 14, Sprites.INK);
            for (int i = 0; i < 3; i++)
                Sprites.pixelArt(g, Sprites.STAR, 176 + i * 30, cy + 14, 3, i >= RecordBook.stars(b.satisfaction()));
            String line = "만족도 " + percent(b.satisfaction()) + "   판매 " + b.sales() + "   골드 " + b.gold()
                    + (versus ? "   (상대 " + b.opponent() + ", " + resultText(b.result()) + (b.opponentLeft() ? ", 상대 나감" : "") + ")"
                            : "   손님 " + b.customers());
            Sprites.text(g, line, 96, cy + 66, 15, Sprites.RED);
            // 위 줄 오른쪽: 기록 날짜, 2P는 전적을 함께 표시
            Sprites.text(g, date(b.timeMs()), 280, cy + 30, 12, Sprites.INK);
            if (versus) rightText(g, tally, W - 40, cy + 30, 15, BROWN);
        }
        Sprites.text(g, "최근 영업 " + RecordBook.RECENT + "회 (최신순)", 28, 228, 13, Sprites.INK);
        g.setColor(Sprites.RED); g.fillRoundRect(24, 232, W - 48, 28, 8, 8);
        int[] xs = columns();
        String[] hs = headers();
        for (int i = 0; i < hs.length; i++) Sprites.center(g, hs[i], xs[i], 251, 13, Color.WHITE);
        if (recent.size() > 5) Sprites.center(g, "아래로 스크롤", W / 2, TABLE_Y + ROW * 5 + 22, 11, new Color(150, 120, 90));
    }

    // 표 내용 (스크롤 영역 기준 좌표, 창 기준 x에서 26을 뺌)
    private void paintRows(Graphics2D g) {
        if (recent.isEmpty()) {
            Sprites.center(g, "기록이 없어요", (W - 52) / 2, 30, 14, new Color(150, 120, 90));
            return;
        }
        int[] xs = columns();
        for (int j = 0; j < recent.size(); j++) {
            var e = recent.get(j);
            int ry = j * ROW;
            g.setColor(j == 0 ? new Color(255, 226, 140) : j % 2 == 1 ? new Color(255, 252, 242) : new Color(250, 240, 220));
            g.fillRect(0, ry, W - 52, ROW - 4);
            String[] cells = versus
                    ? new String[]{date(e.timeMs()), resultText(e.result()), e.opponent(), percent(e.satisfaction()), "" + e.sales(), "" + e.gold()}
                    : new String[]{date(e.timeMs()), percent(e.satisfaction()), "" + e.sales(), "" + e.gold(), "" + e.customers()};
            for (int i = 0; i < cells.length; i++) {
                Color color = Sprites.INK;
                if (versus && i == 1) color = e.result() == 'W' ? Sprites.RED : e.result() == 'L' ? new Color(60, 90, 170) : Sprites.INK;
                Sprites.center(g, cells[i], xs[i] - 26, ry + 23, 13, color);
            }
            if (j == 0) {
                Sprites.rounded(g, 4, ry + 11, 34, 14, 4, Sprites.RED, null);
                Sprites.center(g, "최근", 21, ry + 22, 9, Color.WHITE);
            }
            boolean isBest = best.isPresent() && best.get().equals(e);
            int bx = xs[xs.length - 1] - 26;
            if (isBest && e.opponentLeft()) {
                badge(g, "최고", bx, ry + 3, 40, 14, 9, GOLD);
                badge(g, "상대 나감", bx, ry + 19, 60, 14, 9, BROWN);
            } else if (isBest) {
                badge(g, "최고", bx, ry + 9, 52, 18, 11, GOLD);
            } else if (e.opponentLeft()) {
                badge(g, "상대 나감", bx, ry + 9, 76, 18, 11, BROWN);
            }
        }
    }

    private static void badge(Graphics2D g, String text, int cx, int y, int w, int h, int size, Color fill) {
        Sprites.rounded(g, cx - w / 2, y, w, h, 5, fill, Sprites.INK);
        Sprites.center(g, text, cx, y + h - (h - size) / 2 - 1, size, Color.WHITE);
    }

    private static void rightText(Graphics2D g, String text, int right, int y, int size, Color color) {
        g.setFont(Sprites.font(size, Font.BOLD));
        Sprites.text(g, text, right - g.getFontMetrics().stringWidth(text), y, size, color);
    }

    private static long count(List<RecordBook.Entry> all, char result) {
        return all.stream().filter(e -> e.result() == result).count();
    }

    private static String percent(int satisfaction) { return satisfaction < 0 ? "-" : satisfaction + "%"; }
    private static String resultText(char result) { return switch (result) { case 'W' -> "승"; case 'L' -> "패"; case 'D' -> "무"; default -> "-"; }; }
    private static String date(long timeMs) { return new SimpleDateFormat("MM/dd HH:mm").format(new Date(timeMs)); }

    private static final String[] TROPHY = {"..kkkkkkk..", "kkkyyywykkk", "k.kyyyyyk.k", "k.kyyyyyk.k", "kkkyyyyykkk",
            "...kyyyk...", "....kyk....", "....kyk....", "..kkkkkkk..", "..kyyyyyk..", "..kkkkkkk.."};
}
