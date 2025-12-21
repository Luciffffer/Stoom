package be.kdg.ipj3.chess.backend.infrastructure.messaging.consumer;

import be.kdg.ipj3.chess.backend.application.messaging.GameQueueMessageEventHandler;
import be.kdg.ipj3.chess.backend.application.messaging.dto.HumanPlayerDto;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.lobby.LobbyId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.net.URI;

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
        log.info("Players: {}", message.players());
        handler.handleLobbyStartRequest(
                new LobbyId(message.lobbyId()),
                message.players().stream()
                        .map(playerDto -> new HumanPlayerDto(
                                new UserId(playerDto.playerId()),
                                playerDto.username(),
                                playerDto.profilePictureUrl() == null ? null : URI.create(playerDto.profilePictureUrl())
                        ))
                        .toList(),
                message.aiPlayers().stream()
                        .map(AiBotId::new)
                        .toList()
        );
    }

}
