package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartRequestEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;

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

        // Get the AI type IDs for games with AI opponents
        var aiTypeIds = event.getAiTypeIds();

        log.info("Publishing LobbyStartRequestEvent to RabbitMQ for lobbyId: {} with routing key: {} and AI types: {}",
                event.getLobbyId().id(), routingKey, aiTypeIds);

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.LOBBY_EVENTS_EXCHANGE_NAME,
                routingKey,
                new LobbyStartRequestMessage(
                        event.getLobbyId().id(),
                        users.map(user -> new LobbyStartRequestMessage.PlayerDto(
                                user.id(),
                                user.username(),
                                user.avatarUrl()
                        )).toList(),
                        aiTypeIds
                )
        );
    }

}
