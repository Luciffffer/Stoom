package be.kdg.ipj3.chess.backend.infrastructure.websocket;

public class StompMessage {
    // The client's STOMP destination (/topic/...)
    public String destination;
    public Object payload;

    public StompMessage() {} // Jackson

    public StompMessage(String destination, Object payload) {
        this.destination = destination;
        this.payload = payload;
    }
}