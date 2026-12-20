package bunsik.client;

import bunsik.client.ui.GameFrame;
import javax.swing.SwingUtilities;

// Swing 화면을 다루는 EDT에서 GameFrame을 열어 게임을 시작한다.
public final class ClientMain {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame(args.length > 0 && "--preview".equals(args[0])).setVisible(true));
    }
}
