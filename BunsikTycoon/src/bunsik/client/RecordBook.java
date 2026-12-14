package bunsik.client;

import bunsik.common.GameConfig;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 닉네임별 개인 영업 기록 (이 PC의 records 폴더, 한 줄에 한 판)
 * 줄 형식: 시각(ms)|모드(1P, 2P)|만족도|판매|골드|손님|결과(W, L, D, -)|상대 닉네임|상대 나감(0, 1)
 */
public final class RecordBook {
    public record Entry(long timeMs, boolean versus, int satisfaction, int sales, int gold, int customers,
            char result, String opponent, boolean opponentLeft) {
        String encode() {
            return String.join("|", "" + timeMs, versus ? "2P" : "1P", "" + satisfaction, "" + sales, "" + gold,
                    "" + customers, "" + result, opponent, opponentLeft ? "1" : "0");
        }

        static Entry parse(String line) {
            String[] f = line.split("\\|", -1);
            if (f.length != 9 || f[6].length() != 1) throw new IllegalArgumentException("Invalid record");
            return new Entry(Long.parseLong(f[0]), f[1].equals("2P"), Integer.parseInt(f[2]), Integer.parseInt(f[3]),
                    Integer.parseInt(f[4]), Integer.parseInt(f[5]), f[6].charAt(0), f[7], f[8].equals("1"));
        }
    }

    /** 최고 기록 기준: 2P 승패와 같이 만족도, 같으면 판매 수 */
    public static final Comparator<Entry> BETTER = Comparator.comparingInt(Entry::satisfaction)
            .thenComparingInt(Entry::sales);
    public static final int RECENT = 10;

    private final Path file;

    public RecordBook(Path folder, String nickname) {
        // 닉네임을 파일 이름으로 쓸 수 있게 변환 (Windows에서 쓸 수 없는 *도 변환)
        String name = URLEncoder.encode(nickname, StandardCharsets.UTF_8).replace("*", "%2A");
        this.file = folder.resolve(name + ".txt");
    }

    public static RecordBook of(String nickname) {
        return new RecordBook(Path.of("records"), nickname);
    }

    /** 만족도별 별 개수 0~3 (떠난 손님이 없으면 0) */
    public static int stars(int satisfaction) {
        int count = 0;
        for (int limit : GameConfig.STAR_SATISFACTION) if (satisfaction >= limit) count++;
        return count;
    }

    /** 모드별 전체 기록, 최신순 (파일이 없거나 깨진 줄은 건너뜀) */
    public List<Entry> list(boolean versus) {
        List<Entry> out = new ArrayList<>();
        try {
            if (!Files.exists(file)) return out;
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                try {
                    Entry e = Entry.parse(line);
                    if (e.versus() == versus) out.add(e);
                } catch (IllegalArgumentException ignored) {
                }
            }
        } catch (IOException ignored) {
        }
        out.sort(Comparator.comparingLong(Entry::timeMs).reversed());
        return out;
    }

    public Optional<Entry> best(boolean versus) {
        return best(list(versus));
    }

    /** 가장 좋은 기록 (같으면 먼저 세운 기록) */
    public static Optional<Entry> best(List<Entry> entries) {
        return entries.stream().max(BETTER.thenComparing(Comparator.comparingLong(Entry::timeMs).reversed()));
    }

    /** 기록 추가 후 신기록 여부 반환 (같은 모드의 이전 최고보다 좋으면 신기록, 첫 기록도 신기록) */
    public boolean add(Entry entry) {
        Optional<Entry> previous = best(entry.versus());
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, entry.encode() + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            return false;
        }
        return previous.isEmpty() || BETTER.compare(entry, previous.get()) > 0;
    }
}
