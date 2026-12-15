package bunsik.client.ui;

import bunsik.client.SoundPlayer;
import bunsik.client.render.Sprites;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;
import javax.swing.plaf.basic.BasicSliderUI;

/** 소리 설정 창: 배경 음악과 효과음 음량 막대, 스피커를 누르면 음소거와 해제 (바꾸면 바로 적용) */
final class SoundDialog extends JDialog {
    SoundDialog(Window owner, Runnable onChange) {
        super(owner, "소리 설정", ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        JPanel content = new JPanel(null) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                Sprites.quality(g);
                g.setColor(new Color(75, 43, 27)); g.fillRect(0, 0, getWidth(), getHeight());
                Sprites.rounded(g, 8, 8, getWidth() - 16, getHeight() - 16, 12, UiKit.CREAM, Sprites.RED);
                Sprites.center(g, "소리 설정", getWidth() / 2, 52, 26, Sprites.RED);
                Sprites.text(g, "배경 음악", 34, 99, 16, UiKit.INK);
                Sprites.text(g, "효과음", 34, 159, 16, UiKit.INK);
                g.dispose();
            }
        };
        content.setPreferredSize(new Dimension(420, 270));
        setContentPane(content);
        row(content, 88, SoundPlayer.bgmVolume(), SoundPlayer.bgmMuted(), (v, m) -> { SoundPlayer.setBgm(v, m); onChange.run(); });
        row(content, 148, SoundPlayer.sfxVolume(), SoundPlayer.sfxMuted(), (v, m) -> { SoundPlayer.setSfx(v, m); onChange.run(); });
        JButton close = UiKit.button("닫기", new Color(122, 83, 56), this::dispose);
        close.setBounds(140, 200, 140, 44);
        content.add(close);
        getRootPane().setDefaultButton(close);
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "close");
        getRootPane().getActionMap().put("close", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { dispose(); }
        });
        pack();
        setLocationRelativeTo(owner);
    }

    // 음량 막대와 스피커 단추 한 줄 (막대는 방향키로도 조절)
    private static void row(JPanel content, int y, int volume, boolean muted, java.util.function.BiConsumer<Integer, Boolean> apply) {
        JSlider slider = new JSlider(0, 100, volume);
        boolean[] mute = {muted};
        slider.setOpaque(false);
        slider.setUI(new BasicSliderUI(slider) {
            @Override protected Dimension getThumbSize() { return new Dimension(22, 22); }
            @Override public void paintTrack(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create(); Sprites.quality(g);
                int cy = trackRect.y + trackRect.height / 2;
                g.setColor(new Color(220, 205, 180)); g.fillRoundRect(trackRect.x, cy - 5, trackRect.width, 10, 10, 10);
                int filled = thumbRect.x + thumbRect.width / 2 - trackRect.x;
                g.setColor(mute[0] ? new Color(180, 166, 143) : Sprites.RED);
                g.fillRoundRect(trackRect.x, cy - 5, filled, 10, 10, 10);
                g.dispose();
            }
            @Override public void paintThumb(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create(); Sprites.quality(g);
                g.setColor(Sprites.YELLOW); g.fillOval(thumbRect.x + 2, thumbRect.y + 2, 18, 18);
                g.setColor(new Color(126, 43, 27)); g.setStroke(new BasicStroke(3)); g.drawOval(thumbRect.x + 2, thumbRect.y + 2, 18, 18);
                g.dispose();
            }
            @Override public void paintFocus(Graphics g) { }
        });
        slider.setBounds(130, y - 12, 210, 34);
        JButton speaker = new JButton() {
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create(); Sprites.quality(g);
                boolean off = mute[0] || slider.getValue() == 0;
                int p = 3, x = 4, top = (getHeight() - 8 * p) / 2;
                String[] cone = {"....kk", "...kkk", "kkkkkk", "kkkkkk", "kkkkkk", "kkkkkk", "...kkk", "....kk"};
                g.setColor(new Color(126, 43, 27));
                for (int r = 0; r < cone.length; r++) for (int c = 0; c < 6; c++)
                    if (cone[r].charAt(c) == 'k') g.fillRect(x + c * p, top + r * p, p, p);
                if (off) {
                    g.setColor(Sprites.RED); g.setStroke(new BasicStroke(3));
                    g.drawLine(x + 22, top + 7, x + 32, top + 17); g.drawLine(x + 32, top + 7, x + 22, top + 17);
                } else {
                    g.fillRect(x + 21, top + 9, p, 6); g.fillRect(x + 27, top + 4, p, 16);
                }
                g.dispose();
            }
        };
        speaker.setContentAreaFilled(false); speaker.setBorderPainted(false); speaker.setFocusPainted(false);
        speaker.setOpaque(false);
        speaker.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        speaker.setToolTipText("음소거");
        speaker.getAccessibleContext().setAccessibleName("음소거");
        speaker.setBounds(350, y - 14, 44, 36);
        speaker.addActionListener(e -> {
            mute[0] = !mute[0];
            apply.accept(slider.getValue(), mute[0]);
            slider.repaint(); speaker.repaint();
        });
        slider.addChangeListener(e -> { apply.accept(slider.getValue(), mute[0]); speaker.repaint(); });
        content.add(slider);
        content.add(speaker);
    }
}
