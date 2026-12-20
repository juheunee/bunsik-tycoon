package bunsik.common;

/** README 7-4와 SPEC 4에 정의된 메시지 종류 (값 순서도 해당 문서 기준) */
public enum MessageType {
    HELLO, READY, MOVE, INTERACT, COOK, DISCARD, LEAVE,
    WELCOME, REJECT, LOBBY, START, COUNTDOWN, STATE,
    OPEN_KITCHEN, COOK_DONE, TOAST, GAME_OVER, CHAT,
    PING, PAUSE, STORE_INFO, BUY, SERVE, EFFECT
}