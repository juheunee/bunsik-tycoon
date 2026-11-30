package bunsik.server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** 서버 로그 기록 (관리자 창과 실행 폴더의 logs 파일, 여러 스레드에서 호출) */
public final class ServerLogger {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ServerFrame frame;
    private final Path dir = Paths.get("logs");
    // 파일 저장 실패 안내는 한 번만 (저장 실패해도 화면 로그와 게임은 계속)
    private boolean fileFailed;

    public ServerLogger(ServerFrame frame) {
        this.frame = frame;
    }

    /** 시간 포함 로그 한 줄 (관리자 창 + logs/server-날짜.log) */
    public synchronized void log(String text) {
        LocalDateTime now = LocalDateTime.now();
        String line = "[" + now.format(TIME) + "] " + text;
        frame.appendLine(line);
        write(dir.resolve("server-" + now.format(DATE) + ".log"), line);
    }

    /** 게임 결과 한 줄 (logs/results.csv: 일시,모드,승자슬롯,닉네임:만족도:판매:골드:손님;...) */
    public synchronized void recordResult(boolean versus, int winner, String players) {
        String line = String.join(",",
                LocalDateTime.now().format(DATE_TIME),
                versus ? "경쟁" : "혼자",
                String.valueOf(winner),
                players);
        write(dir.resolve("results.csv"), line);
    }

    private void write(Path file, String line) {
        try {
            Files.createDirectories(dir);
            Files.writeString(file, line + System.lineSeparator(), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            if (!fileFailed) {
                fileFailed = true;
                frame.appendLine("[로그 파일 저장 실패] " + e.getMessage());
            }
        }
    }
}
