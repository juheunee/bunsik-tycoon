package bunsik.client.ui;

import bunsik.client.render.Sprites;
import bunsik.common.UpgradeType;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Window;
import java.util.EnumMap;
import java.util.function.Consumer;

/**
 * 골드 상점 창 (도움말 창과 같은 모양, 구매 판단은 서버)
 * 키보드 포커스를 가져가지 않아 연 채로 이동 가능, 숫자 키 강화는 게임 화면의 키 바인딩에서 press로 전달
 */
public final class ShopPanel extends JDialog {

    private static final long serialVersionUID = 1L;
    private static final Color SUB = new Color(133, 87, 52), ROW = new Color(250, 240, 220);
    private static final Color MAX = new Color(122, 83, 56);
    private static final int ROW_Y = 120, ROW_GAP = 66;

    private final JPanel content;
    private final Consumer<UpgradeType> onBuy;
    private final EnumMap<UpgradeType, JButton> buttons = new EnumMap<>(UpgradeType.class);
    private final int[] levels = new int[UpgradeType.values().length];
    private int gold;

    /** onBuy: 구매 버튼 클릭이나 숫자 키 입력 시 호출 (BUY 메시지 전송용) */
    public ShopPanel(Window owner, Consumer<UpgradeType> onBuy) {
        super(owner, "골드 상점");
        this.onBuy = onBuy;
        setFocusableWindowState(false);
        setResizable(false);
        content = new JPanel(null) {
            private static final long serialVersionUID = 1L;
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D)graphics.create();
                Sprites.quality(g);
                paintShop(g, getWidth(), getHeight());
                g.dispose();
            }
        };
        UpgradeType[] types = UpgradeType.values();
        content.setPreferredSize(new Dimension(480, ROW_Y + types.length * ROW_GAP + 24));
        for (UpgradeType type : types) place(type, buyButton(type));
        setContentPane(content);
        refresh(0, 0, 0, 0);
        pack();
    }

    private JButton buyButton(UpgradeType type) {
        return UiKit.button("", Sprites.RED, () -> onBuy.accept(type));
    }

    // 강화 줄의 오른쪽에 버튼 배치 (최고 단계는 갈색 버튼, 새 게임으로 단계가 내려가면 구매 버튼으로 되돌림)
    private void place(UpgradeType type, JButton button) {
        JButton old = buttons.put(type, button);
        if (old != null) content.remove(old);
        button.setFocusable(false);
        button.setBounds(318, ROW_Y + type.ordinal() * ROW_GAP + 9, 110, 40);
        content.add(button);
    }

    // 배경과 제목은 도움말 창과 같고, 줄마다 숫자 키, 강화 이름, 단계 칸을 그림
    private void paintShop(Graphics2D g, int width, int height) {
        g.setColor(new Color(75, 43, 27));
        g.fillRect(0, 0, width, height);
        Sprites.rounded(g, 8, 8, width - 16, height - 16, 12, UiKit.CREAM, Sprites.RED);
        Sprites.center(g, "골드 상점", width / 2, 61, 30, Sprites.RED);
        Sprites.center(g, "보유 골드 " + gold + "G", width / 2, 100, 16, UiKit.INK);
        UpgradeType[] types = UpgradeType.values();
        for (int i = 0; i < types.length; i++) {
            int y = ROW_Y + i * ROW_GAP, max = types[i].maxLevel();
            Sprites.rounded(g, 36, y, 408, 56, 10, i % 2 == 0 ? Color.WHITE : ROW, null);
            keyCap(g, String.valueOf(i + 1), 52, y + 15);
            Sprites.text(g, types[i].label, 100, y + 25, 15, UiKit.INK);
            Sprites.text(g, "Lv." + levels[i] + "/" + max, 100, y + 45, 13, SUB);
            for (int k = 0; k < max; k++) {
                Sprites.rounded(g, 160 + k * 18, y + 34, 13, 13, 4, k < levels[i] ? UiKit.ORANGE : Color.WHITE, SUB);
            }
        }
    }

    // 도움말 조작 탭과 같은 흰 키 모양 상자
    private static void keyCap(Graphics2D g, String key, int x, int y) {
        g.setFont(Sprites.font(12, Font.BOLD));
        int w = Math.max(28, g.getFontMetrics().stringWidth(key) + 16);
        Sprites.rounded(g, x, y + 3, w, 24, 6, new Color(173, 140, 100), null);
        Sprites.rounded(g, x, y, w, 24, 6, Color.WHITE, MAX);
        Sprites.center(g, key, x + w / 2, y + 17, 12, UiKit.INK);
    }

    /** 숫자 키 입력을 해당 구매 버튼 클릭으로 처리 (골드 부족, 최고 단계로 비활성이면 무시) */
    public void press(UpgradeType type) {
        buttons.get(type).doClick(0);
    }

    /** 최신 골드(STATE)와 강화 단계(STORE_INFO)로 버튼 갱신 (화면 스레드에서 호출) */
    public void refresh(int gold, int moveLevel, int cookLevel, int tableLevel) {
        this.gold = gold;
        update(UpgradeType.MOVE_SPEED, moveLevel);
        update(UpgradeType.COOK_SPEED, cookLevel);
        update(UpgradeType.TABLE, tableLevel);
        repaint();
    }

    private void update(UpgradeType type, int level) {
        boolean wasMax = levels[type.ordinal()] >= type.maxLevel();
        levels[type.ordinal()] = level;
        if (level >= type.maxLevel()) {
            if (!wasMax) place(type, UiKit.button("최고 단계", MAX, () -> { }));
            buttons.get(type).setEnabled(false);
            return;
        }
        if (wasMax) place(type, buyButton(type));
        JButton button = buttons.get(type);
        int price = type.priceFor(level);
        button.setText(price + "G");
        button.setEnabled(gold >= price);
    }
}
