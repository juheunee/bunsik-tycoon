package bunsik.client.ui;

import java.net.URL;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.ImageIcon;

/** The only emoticon codes that the game client sends and renders as images. */
enum Emoticons {
    SMILE(":smile:", "smile.png", "웃는 얼굴"),
    CRY(":cry:", "cry.png", "우는 얼굴"),
    HEART(":heart:", "heart.png", "하트"),
    BROKEN_HEART(":broken_heart:", "broken-heart.png", "깨진 하트"),
    FIRE(":fire:", "fire.png", "불꽃"),
    TROPHY(":trophy:", "trophy.png", "트로피");

    private static final Pattern CODE = Pattern.compile(":[^:\\s]+:");
    final String code;
    final String label;
    private final ImageIcon icon;

    Emoticons(String code, String filename, String label) {
        this.code = code;
        this.label = label;
        URL resource = Emoticons.class.getResource("/emoticons/" + filename);
        icon = resource == null ? null : new ImageIcon(resource);
    }

    ImageIcon icon() { return icon != null && icon.getIconWidth() > 0 ? icon : null; }

    static Emoticons byCode(String code) {
        for (Emoticons value : values()) if (value.code.equals(code)) return value;
        return null;
    }

    static Matcher codes(String text) { return CODE.matcher(text); }

    static boolean hasUnsupportedCode(String text) {
        Matcher matcher = codes(text);
        while (matcher.find()) if (byCode(matcher.group()) == null) return true;
        return false;
    }
}
