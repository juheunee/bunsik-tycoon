package bunsik.common;

/** 손님 유형 (STORE_INFO에는 순서 번호 0, 1, 2로 전송) */
public enum CustomerType {
    NORMAL, VIP, RELAXED;

    /** STORE_INFO 숫자 → 유형 (범위 밖이면 IllegalArgumentException) */
    public static CustomerType fromCode(String code) {
        return switch (code) {
            case "0" -> NORMAL;
            case "1" -> VIP;
            case "2" -> RELAXED;
            default -> throw new IllegalArgumentException("Invalid customer type: " + code);
        };
    }

    public String code() {
        return String.valueOf(ordinal());
    }
}
