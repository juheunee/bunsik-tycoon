package bunsik.common;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * STATE 보조 정보: 단계, 손님 유형, 강화 단계, 콤보
 * (STORE_INFO|슬롯|단계|테이블 손님 유형|대기줄 손님 유형|이동Lv|조리Lv|테이블Lv|콤보)
 * 손님 유형은 0 일반, 1 VIP, 2 느긋한 손님. 빈 테이블은 0
 */
public record StoreInfo(int slot, int stage, List<CustomerType> tableTypes, List<CustomerType> queueTypes,
        int moveLevel, int cookLevel, int tableLevel, int combo) {

    public StoreInfo {
        tableTypes = List.copyOf(tableTypes);
        queueTypes = List.copyOf(queueTypes);
        if (slot < 0 || slot > 1 || stage < 1 || tableTypes.isEmpty()
                || queueTypes.size() > GameConfig.QUEUE_CAPACITY
                || moveLevel < 0 || cookLevel < 0 || tableLevel < 0 || combo < 0) {
            throw new IllegalArgumentException("Invalid store info");
        }
    }

    public Message toMessage() {
        return new Message(MessageType.STORE_INFO, slot, stage, codes(tableTypes), codes(queueTypes),
                moveLevel, cookLevel, tableLevel, combo);
    }

    /** 형식 오류 시 IllegalArgumentException */
    public static StoreInfo fromMessage(Message m) {
        if (m.type() != MessageType.STORE_INFO || m.size() != 8) {
            throw new IllegalArgumentException("Invalid STORE_INFO field count");
        }
        return new StoreInfo(m.getInt(0), m.getInt(1), parseCodes(m.get(2)), parseCodes(m.get(3)),
                m.getInt(4), m.getInt(5), m.getInt(6), m.getInt(7));
    }

    // 유형 번호를 쉼표로 연결, 빈 목록은 -
    private static String codes(List<CustomerType> values) {
        if (values.isEmpty()) {
            return "-";
        }
        return values.stream().map(CustomerType::code).collect(Collectors.joining(","));
    }

    private static List<CustomerType> parseCodes(String text) {
        List<CustomerType> out = new ArrayList<>();
        if ("-".equals(text)) {
            return out;
        }
        for (String v : text.split(",", -1)) {
            out.add(CustomerType.fromCode(v));
        }
        return out;
    }
}
