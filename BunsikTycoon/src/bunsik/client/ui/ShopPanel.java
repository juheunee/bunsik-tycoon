package bunsik.client.ui;

import bunsik.common.UpgradeType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.EnumMap;
import java.util.function.Consumer;

/** 골드 상점 창 (키보드 포커스를 가져가지 않아 연 채로 이동 가능, 구매 판단은 서버) */
public final class ShopPanel extends JDialog {

    private static final long serialVersionUID = 1L;

    private final JLabel goldLabel = new JLabel("보유 골드 0G");
    private final EnumMap<UpgradeType, JButton> buttons = new EnumMap<>(UpgradeType.class);

    /** onBuy: 구매 버튼 클릭 시 호출 (BUY 메시지 전송용) */
    public ShopPanel(Window owner, Consumer<UpgradeType> onBuy) {
        super(owner, "골드 상점 (B: 닫기)");
        setFocusableWindowState(false);
        JPanel panel = new JPanel(new GridLayout(UpgradeType.values().length + 1, 1, 6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(goldLabel);
        for (UpgradeType type : UpgradeType.values()) {
            JButton button = new JButton();
            button.setFocusable(false);
            button.addActionListener(e -> onBuy.accept(type));
            buttons.put(type, button);
            panel.add(button);
        }
        setContentPane(panel);
        refresh(0, 0, 0, 0);
        pack();
    }

    /** 최신 골드(STATE)와 강화 단계(STORE_INFO)로 버튼 갱신 (화면 스레드에서 호출) */
    public void refresh(int gold, int moveLevel, int cookLevel, int tableLevel) {
        goldLabel.setText("보유 골드 " + gold + "G");
        update(UpgradeType.MOVE_SPEED, moveLevel, gold);
        update(UpgradeType.COOK_SPEED, cookLevel, gold);
        update(UpgradeType.TABLE, tableLevel, gold);
    }

    private void update(UpgradeType type, int level, int gold) {
        JButton button = buttons.get(type);
        if (level >= type.maxLevel()) {
            button.setText(type.label + "  Lv." + level + "/" + type.maxLevel() + "  (최고 단계)");
            button.setEnabled(false);
            return;
        }
        int price = type.priceFor(level);
        button.setText(type.label + "  Lv." + level + "/" + type.maxLevel() + "  -> " + price + "G 구매");
        button.setEnabled(gold >= price);
    }
}
