package bunsik.client.ui;

import bunsik.common.Message;
import bunsik.common.MessageType;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.FutureTask;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.text.StyleConstants;

public final class EmoticonChatTest {
    public static void main(String[] args) throws Exception {
        FutureTask<Void> task = new FutureTask<>(() -> {
            List<Message> sent = new ArrayList<>();
            ChatPanel chat = new ChatPanel(sent::add, () -> { }, () -> { });
            chat.setGameMode(false);
            for (Emoticons emoticon : Emoticons.values()) {
                check(emoticon.icon() != null, emoticon.code + " PNG resource loaded");
            }
            chat.input().setText(":unknown:");
            chat.input().postActionEvent();
            check(sent.isEmpty(), "unknown code not sent");
            chat.input().setText("안녕 :smile:");
            chat.input().postActionEvent();
            check(sent.size() == 1 && sent.get(0).get(0).equals("안녕 :smile:"), "text and code sent as CHAT");
            chat.append(new Message(MessageType.CHAT, 7, "Peer",
                    "안녕 :smile: :unknown: :heart: :broken_heart: :cry: :fire: :trophy:"));
            var document = ((javax.swing.JTextPane) ((javax.swing.JScrollPane) chat.getComponent(0))
                    .getViewport().getView()).getStyledDocument();
            String text = document.getText(0, document.getLength());
            check(text.contains(":unknown:") && !text.contains(":smile:") && !text.contains(":heart:")
                    && !text.contains(":broken_heart:") && !text.contains(":cry:")
                    && !text.contains(":fire:") && !text.contains(":trophy:"),
                    "allowed codes become images, unknown code stays text");
            int icons = 0;
            for (int i = 0; i < document.getLength(); i++) {
                if (StyleConstants.getIcon(document.getCharacterElement(i).getAttributes()) != null) icons++;
            }
            check(icons == 6, "all six images rendered");
            JPanel controls = (JPanel) chat.getComponent(1);
            JPanel choices = (JPanel) controls.getComponent(0);
            check(((JButton) choices.getComponent(0)).getToolTipText().contains(":smile:")
                    && ((JButton) choices.getComponent(1)).getToolTipText().contains(":cry:")
                    && ((JButton) choices.getComponent(2)).getToolTipText().contains(":heart:")
                    && ((JButton) choices.getComponent(3)).getToolTipText().contains(":broken_heart:")
                    && ((JButton) choices.getComponent(4)).getToolTipText().contains(":fire:")
                    && ((JButton) choices.getComponent(5)).getToolTipText().contains(":trophy:"),
                    "button order is smile, crying, heart, broken heart, fire, trophy");
            ((JButton) choices.getComponent(2)).doClick();
            check(sent.size() == 2 && sent.get(1).get(0).equals(":heart:"), "button sends approved code");
            chat.input().setText("normal text");
            chat.input().postActionEvent();
            check(sent.size() == 3 && sent.get(2).get(0).equals("normal text"), "ordinary chat remains usable");
            chat.setGameMode(true);
            chat.beginGameInput();
            chat.enterReleased();
            ((JButton) choices.getComponent(0)).doClick();
            check(sent.size() == 4 && sent.get(3).get(0).equals(":smile:") && !chat.isEditing(),
                    "game button sends and restores controls");
            chat.setGameMode(false);
            ((JButton) choices.getComponent(1)).doClick();
            ((JButton) choices.getComponent(3)).doClick();
            check(sent.size() == 6 && sent.get(4).get(0).equals(":cry:")
                    && sent.get(5).get(0).equals(":broken_heart:"), "new buttons send approved codes");
            ((JButton) choices.getComponent(4)).doClick();
            ((JButton) choices.getComponent(5)).doClick();
            check(sent.size() == 8 && sent.get(6).get(0).equals(":fire:")
                    && sent.get(7).get(0).equals(":trophy:"), "game reaction buttons send approved codes");
            System.out.println("EmoticonChatTest: PASS (allowlist, buttons, images, text)");
            return null;
        });
        SwingUtilities.invokeAndWait(task);
        task.get();
    }

    private static void check(boolean valid, String reason) {
        if (!valid) throw new AssertionError(reason);
    }
}
