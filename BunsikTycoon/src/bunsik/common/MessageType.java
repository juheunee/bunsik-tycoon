package bunsik.common;

/** 클라이언트와 서버가 메시지 첫 항목으로 주고받는 명령과 알림의 종류다. */
public enum MessageType {
    HELLO, READY, MOVE, INTERACT, COOK, DISCARD, LEAVE,
    WELCOME, REJECT, LOBBY, START, COUNTDOWN, STATE,
    OPEN_KITCHEN, COOK_DONE, TOAST, GAME_OVER, CHAT,
    PING, PAUSE, STORE_INFO, BUY, SERVE, EFFECT
}