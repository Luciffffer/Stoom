package be.kdg.ipj3.chess.backend.infrastructure.messaging.consumer;

import be.kdg.ipj3.chess.backend.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQGameQueueMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameQueueMessageConsumer.class);

    @RabbitListener(queues = RabbitMQConstants.GAME_QUEUE_NAME)
    void onLobbyStartRequestMessage(LobbyStartRequestMessage message) {
        log.info("Received LobbyStartRequestMessage for lobbyId: {}", message.lobbyId());
    }

}
