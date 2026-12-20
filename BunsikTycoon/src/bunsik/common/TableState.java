package bunsik.common;

// 빈 테이블부터 손님이 떠난 뒤 치워야 하는 상태까지 구분한다.
public enum TableState { EMPTY, WAITING_ORDER, WAITING_FOOD, EATING, DIRTY }
