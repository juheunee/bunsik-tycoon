package bunsik.common;

/** EFFECT 메시지 종류: 화면 연출과 효과음을 위한 서버 판정 결과 (값의 의미는 종류별) */
public enum EffectType {
    /** 그릇 치움 골드 획득 (값: 얻은 골드) */
    GOLD,
    /** 음식 폐기 벌점 (값: 실제로 빠진 골드, 골드가 0이면 0) */
    PENALTY,
    /** 주문 받음 (값: 테이블 번호) */
    ORDER,
    /** 서빙 완료 (값: 테이블 번호) */
    SERVE,
    /** 화난 손님 퇴장 (값: 0) */
    ANGRY,
    /** 단계 상승 (값: 새 단계) */
    STAGE,
    /** 상점 구매 (값: 쓴 골드) */
    BUY
}
