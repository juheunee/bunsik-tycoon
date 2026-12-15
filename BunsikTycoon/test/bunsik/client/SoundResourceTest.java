package bunsik.client;

import java.io.BufferedInputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;

/** 효과음과 배경 음악 종류마다 클래스 경로에 Java가 재생할 수 있는 PCM WAV 파일이 있는지 확인 */
public final class SoundResourceTest {
    public static void main(String[] args) throws Exception {
        List<String> paths = new ArrayList<>();
        for (var sfx : SoundPlayer.Sfx.values()) paths.add("/sounds/" + sfx.name().toLowerCase(Locale.ROOT) + ".wav");
        for (var bgm : SoundPlayer.Bgm.values()) paths.add("/sounds/bgm-" + bgm.name().toLowerCase(Locale.ROOT) + ".wav");
        for (String path : paths) {
            var raw = SoundResourceTest.class.getResourceAsStream(path);
            check(raw != null, "sound file exists: " + path);
            try (var in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                var encoding = in.getFormat().getEncoding();
                check(encoding == AudioFormat.Encoding.PCM_SIGNED || encoding == AudioFormat.Encoding.PCM_UNSIGNED,
                        "PCM WAV: " + path);
                check(in.getFrameLength() > 0, "not empty: " + path);
            }
        }
        System.out.println("SoundResourceTest: PASS (" + paths.size() + " files)");
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
