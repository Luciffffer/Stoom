package be.kdg.ipj3.chess.backend.infrastructure.websocket;

public interface WebSocketMessagePublisher {
    void publish(String destination, Object payload);
}
