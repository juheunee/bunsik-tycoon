package bunsik.client;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

/**
 * 효과음과 배경 음악 재생 (클래스 경로 /sounds/이름.wav, PCM WAV만 지원)
 * 파일이 없거나 소리 장치가 없으면 조용히 건너뜀. 재생은 전용 스레드에서 실행해 화면 스레드를 막지 않음
 */
public final class SoundPlayer {
    private SoundPlayer() { }

    /** 효과음 종류 (파일 이름: 소문자 이름, 예: GOLD → /sounds/gold.wav) */
    public enum Sfx { GOLD, PENALTY, COMBO, ORDER, SERVE, ANGRY, STAGE, BUY, COOK_DONE, COUNTDOWN, WIN, LOSE, BUTTON }

    /** 배경 음악 종류 (파일 이름: bgm-소문자 이름, 예: TITLE → /sounds/bgm-title.wav) */
    public enum Bgm { TITLE, GAME }

    private record Sound(AudioFormat format, byte[] data) { }

    private static final ExecutorService PLAYER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "sound-player");
        t.setDaemon(true);
        return t;
    });
    private static final Map<String, Optional<Sound>> CACHE = new HashMap<>();

    // 음량 0~100과 음소거 (화면 스레드에서 바꾸고 재생 스레드에서 읽음)
    private static volatile int bgmVolume = 60, sfxVolume = 80;
    private static volatile boolean bgmMuted, sfxMuted;
    // 재생 스레드 전용: 지금 반복 재생 중인 배경 음악
    private static Clip bgmClip;
    private static Bgm bgmPlaying;

    public static void play(Sfx sfx) {
        if (sfxMuted || sfxVolume == 0) return;
        PLAYER.execute(() -> load("/sounds/" + sfx.name().toLowerCase(Locale.ROOT) + ".wav").ifPresent(sound -> {
            Clip clip = open(sound, sfxVolume);
            if (clip == null) return;
            clip.addLineListener(e -> { if (e.getType() == LineEvent.Type.STOP) clip.close(); });
            clip.start();
        }));
    }

    /** 배경 음악 바꾸기 (같은 곡이면 그대로, null이면 정지) */
    public static void bgm(Bgm next) {
        PLAYER.execute(() -> {
            if (next == bgmPlaying) return;
            stopBgm();
            bgmPlaying = next;
            if (next == null) return;
            load("/sounds/bgm-" + next.name().toLowerCase(Locale.ROOT) + ".wav").ifPresent(sound -> {
                bgmClip = open(sound, bgmVolume);
                if (bgmClip == null) return;
                applyBgmVolume();
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            });
        });
    }

    public static int bgmVolume() { return bgmVolume; }
    public static int sfxVolume() { return sfxVolume; }
    public static boolean bgmMuted() { return bgmMuted; }
    public static boolean sfxMuted() { return sfxMuted; }

    public static void setBgm(int volume, boolean muted) {
        bgmVolume = Math.clamp(volume, 0, 100);
        bgmMuted = muted;
        PLAYER.execute(SoundPlayer::applyBgmVolume);
    }

    public static void setSfx(int volume, boolean muted) {
        sfxVolume = Math.clamp(volume, 0, 100);
        sfxMuted = muted;
    }

    private static void stopBgm() {
        if (bgmClip != null) {
            bgmClip.close();
            bgmClip = null;
        }
    }

    private static void applyBgmVolume() {
        if (bgmClip != null) setGain(bgmClip, bgmMuted ? 0 : bgmVolume);
    }

    // 파일 한 번만 읽어 보관 (없거나 읽지 못하면 빈 값)
    private static Optional<Sound> load(String path) {
        return CACHE.computeIfAbsent(path, key -> {
            InputStream raw = SoundPlayer.class.getResourceAsStream(key);
            if (raw == null) return Optional.empty();
            try (AudioInputStream in = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                return Optional.of(new Sound(in.getFormat(), in.readAllBytes()));
            } catch (Exception e) {
                return Optional.empty();
            }
        });
    }

    // 소리 장치가 없거나 형식을 지원하지 않으면 null
    private static Clip open(Sound sound, int volume) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(sound.format(), sound.data(), 0, sound.data().length);
            setGain(clip, volume);
            return clip;
        } catch (Exception e) {
            return null;
        }
    }

    // 음량 0~100을 데시벨로 바꿔 적용 (0은 장치 최솟값)
    private static void setGain(Clip clip, int volume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float db = volume <= 0 ? gain.getMinimum() : (float) (20 * Math.log10(volume / 100.0));
        gain.setValue(Math.clamp(db, gain.getMinimum(), gain.getMaximum()));
    }
}
