package be.kdg.ipj3.platform.backend.common.infrastructure.websockets;

public interface WebSocketMessagePublisher {
    void publish(String destination, Object payload);
}
