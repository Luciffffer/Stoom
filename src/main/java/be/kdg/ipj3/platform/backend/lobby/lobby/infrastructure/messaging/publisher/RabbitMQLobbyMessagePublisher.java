package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartRequestEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.platform.backend.user.UserApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQLobbyMessagePublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQLobbyMessagePublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final UserApi userApi;

    public RabbitMQLobbyMessagePublisher(
            RabbitTemplate rabbitTemplate,
            UserApi userApi
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.userApi = userApi;
    }

    // Domain event listeners

    @EventListener
    public void handleGameStartRequestedEvent(LobbyStartRequestEvent event) {
        String gameId = event.getGameId().id();
        String routingKey = String.format("lobby.%s.start-request", gameId);

        var users = event.getPlayerIds().stream()
                .map(id -> userApi.getUserById(id.id()));

        log.info("Publishing LobbyStartRequestEvent to RabbitMQ for lobbyId: {} with routing key: {}",
                event.getLobbyId().id(), routingKey);

        rabbitTemplate.convertAndSend( // TODO: make actual AI settings be sent
                RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME,
                routingKey,
                new LobbyStartRequestMessage(
                        event.getLobbyId().id(),
                        users.map(user -> new LobbyStartRequestMessage.PlayerDto(
                                user.getUserId().id(),
                                user.getUsername()
                        )).toList(),
                        !event.getAiDifficulties().isEmpty()
                )
        );
    }

}
