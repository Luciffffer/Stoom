package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.consumer;

import be.kdg.ipj3.anticorruptionlayer.application.messaging.GameQueueMessageEventHandler;
import be.kdg.ipj3.anticorruptionlayer.domain.lobby.LobbyId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import be.kdg.ipj3.messages.LobbyStartRequestMessage;

@Component
public class RabbitMQGameQueueMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameQueueMessageConsumer.class);
    private final GameQueueMessageEventHandler handler;

    public RabbitMQGameQueueMessageConsumer(GameQueueMessageEventHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_QUEUE_NAME)
    void onLobbyStartRequestMessage(LobbyStartRequestMessage message) {
        log.info("Received LobbyStartRequestMessage for lobbyId: {}", message.lobbyId());
        handler.handleLobbyStartRequest(
                new LobbyId(message.lobbyId()),
                message.players().stream()
                        .map(playerDto -> new UserId(playerDto.playerId())
                        )
                        .toList()
        );
    }
}
