package be.kdg.ipj3.chess.backend.infrastructure.websocket;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
public class RedisSubscriber implements  MessageListener {
    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;
    private static final Logger log = LogManager.getLogger(RedisSubscriber.class);

    public RedisSubscriber(SimpMessagingTemplate messagingTemplate, ObjectMapper objectMapper) {
        this.messagingTemplate = messagingTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // Deserialize the Redis message payload into StompMessage
            StompMessage stompMessage = objectMapper.readValue(message.getBody(), StompMessage.class);
            log.info("Received deserialized Redis websocket message: destination {}, payload {}", stompMessage.destination, stompMessage.payload);

            // Forward to STOMP clients
            messagingTemplate.convertAndSend(stompMessage.destination, stompMessage.payload);
        } catch (Exception e) {
            log.error("Failed to deserialize Redis message: {}", new String(message.getBody()), e);
        }
    }
}
