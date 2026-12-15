package bunsik.client;

import java.nio.file.Files;
import java.nio.file.Path;

/** 닉네임별 기록 저장, 최신순, 최고 기록(만족도 → 판매 수), 신기록, 별점 검사 */
public final class RecordBookTest {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("records");
        RecordBook book = new RecordBook(folder, "주흔*/:");
        check(book.list(false).isEmpty() && book.best(false).isEmpty(), "empty book");

        check(book.add(entry(1, false, 70, 20)), "first record is a new record");
        check(!book.add(entry(2, false, 70, 19)), "same satisfaction with fewer sales is not a record");
        check(book.add(entry(3, false, 70, 21)), "same satisfaction with more sales is a record");
        check(!book.add(entry(4, false, 60, 30)), "lower satisfaction is not a record");
        check(book.add(entry(5, true, 40, 5)), "2P keeps its own best");

        var solo = book.list(false);
        check(solo.size() == 4 && solo.getFirst().timeMs() == 4, "1P list newest first");
        check(book.best(false).orElseThrow().timeMs() == 3, "best by satisfaction then sales");
        check(book.list(true).size() == 1 && book.list(true).getFirst().opponentLeft(), "2P entry round trip");
        check(new RecordBook(folder, "주흔*/:").list(false).size() == 4, "same nickname reads the same file");
        check(new RecordBook(folder, "차민").list(false).isEmpty(), "other nickname has its own file");

        check(RecordBook.stars(-1) == 0 && RecordBook.stars(49) == 0 && RecordBook.stars(50) == 1
                && RecordBook.stars(70) == 2 && RecordBook.stars(85) == 3, "stars by satisfaction");
        System.out.println("RecordBookTest: PASS");
    }

    private static RecordBook.Entry entry(long time, boolean versus, int satisfaction, int sales) {
        return new RecordBook.Entry(time, versus, satisfaction, sales, 100, 20,
                versus ? 'W' : '-', versus ? "차민" : "", versus);
    }

    private static void check(boolean condition, String description) {
        if (!condition) throw new AssertionError(description);
    }
}
