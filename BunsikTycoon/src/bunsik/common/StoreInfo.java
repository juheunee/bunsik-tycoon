package bunsik.common;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** STATE 보조 정보: 단계, VIP, 강화 단계 (STORE_INFO|슬롯|단계|테이블VIP|대기줄VIP|이동Lv|조리Lv|테이블Lv) */
public record StoreInfo(int slot, int stage, List<Boolean> vipTables, List<Boolean> vipQueue,
        int moveLevel, int cookLevel, int tableLevel) {

    public StoreInfo {
        vipTables = List.copyOf(vipTables);
        vipQueue = List.copyOf(vipQueue);
        if (slot < 0 || slot > 1 || stage < 1 || vipTables.isEmpty()
                || vipQueue.size() > GameConfig.QUEUE_CAPACITY
                || moveLevel < 0 || cookLevel < 0 || tableLevel < 0) {
            throw new IllegalArgumentException("Invalid store info");
        }
    }

    public Message toMessage() {
        return new Message(MessageType.STORE_INFO, slot, stage, flags(vipTables), flags(vipQueue),
                moveLevel, cookLevel, tableLevel);
    }

    /** 형식 오류 시 IllegalArgumentException */
    public static StoreInfo fromMessage(Message m) {
        if (m.type() != MessageType.STORE_INFO || m.size() != 7) {
            throw new IllegalArgumentException("Invalid STORE_INFO field count");
        }
        return new StoreInfo(m.getInt(0), m.getInt(1), parseFlags(m.get(2)), parseFlags(m.get(3)),
                m.getInt(4), m.getInt(5), m.getInt(6));
    }

    // 0/1을 쉼표로 연결, 빈 목록은 -
    private static String flags(List<Boolean> values) {
        if (values.isEmpty()) {
            return "-";
        }
        return values.stream().map(v -> v ? "1" : "0").collect(Collectors.joining(","));
    }

    private static List<Boolean> parseFlags(String text) {
        List<Boolean> out = new ArrayList<>();
        if ("-".equals(text)) {
            return out;
        }
        for (String v : text.split(",", -1)) {
            if (!v.equals("0") && !v.equals("1")) {
                throw new IllegalArgumentException("Invalid flag: " + v);
            }
            out.add(v.equals("1"));
        }
        return out;
    }
}
