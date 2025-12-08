package be.kdg.ipj3.platform.backend.common.infrastructure.websockets;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import static be.kdg.ipj3.platform.backend.common.infrastructure.config.websockets.WebSocketConstants.WEBSOCKET_CHANNEL;

@Component
public class RedisWebSocketMessagePublisher implements WebSocketMessagePublisher {
    private static final Logger log = LogManager.getLogger(RedisWebSocketMessagePublisher.class);
    private final RedisTemplate<String, Object> redisTemplate;

    public RedisWebSocketMessagePublisher(RedisTemplate<String, Object> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * Publishes a message to the shared Redis Pub/Sub channel.
     * Any other instance listening on this channel will receive it.
     */
    @Override
    public void publish(String destination, Object payload) {
        StompMessage stompMessage = new StompMessage(destination, payload);
        log.info("Publishing message to Redis channel {}: {}", WEBSOCKET_CHANNEL, stompMessage);

        // Publish to chanel
        redisTemplate.convertAndSend(WEBSOCKET_CHANNEL, stompMessage);
    }
}

