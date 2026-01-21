package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.consumer;

import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import be.kdg.ipj3.tictactoe.backend.application.messaging.GameMessageEventHandler;
import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQGameMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameMessageConsumer.class);
    private final GameMessageEventHandler handler;

    public RabbitMQGameMessageConsumer(GameMessageEventHandler handler) {
        this.handler = handler;
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_QUEUE_NAME)
    void onLobbyStartRequestMessage(LobbyStartRequestMessage message) {
        log.info("Received LobbyStartRequestMessage for lobbyId: {}, aiPlayers: {}", message.lobbyId(), message.aiPlayers());
        handler.handleLobbyStartRequest(
                message.lobbyId(),
                message.players().stream().map(p -> new User(
                        new UserId(p.playerId()),
                        p.username()
                )).toList(),
                message.aiPlayers()
        );
    }

}
