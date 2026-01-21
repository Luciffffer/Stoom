package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartRequestEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Component
public class RabbitMQLobbyMessagePublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQLobbyMessagePublisher.class);
    private final RabbitTemplate rabbitTemplate;
    private final UserApi userApi;
    private final PublicFileManager publicFileManager;

    public RabbitMQLobbyMessagePublisher(
            RabbitTemplate rabbitTemplate,
            UserApi userApi,
            PublicFileManager publicFileManager
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.userApi = userApi;
        this.publicFileManager = publicFileManager;
    }

    /**
     * This method listens for the event that a game start has been requested.
     * <p>
     * We use TransactionSynchronizationManager here to solve a "Race Condition":
     * The game backend is so fast that it might respond with "Match Created" before
     * this transaction actually finishes saving the Lobby status to our database.
     * <p>
     * By using 'afterCommit', we ensure the message is ONLY sent to RabbitMQ
     * once our database is 100% updated.
     * <p>
     * Note: We don't use @TransactionalEventListener because Spring Modulith tries
     * to log these events in a DB table with a 255-character limit, which fails
     * for our larger event objects.
     */
    @EventListener
    public void handleGameStartRequestedEvent(LobbyStartRequestEvent event) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publishMessage(event);
                }
            });
        } else {
            publishMessage(event);
        }
    }

    private void publishMessage(LobbyStartRequestEvent event) {
        String gameId = event.getGameId().value();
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
                                publicFileManager.getPublicUrl(user.profile().avatarUrl())
                        )).toList(),
                        aiTypeIds
                )
        );
    }

}
