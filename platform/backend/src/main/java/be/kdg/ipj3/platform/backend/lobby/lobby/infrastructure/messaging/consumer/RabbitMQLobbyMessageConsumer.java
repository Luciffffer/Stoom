package be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.consumer;

import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.messages.GameMatchIntegrityMessage;
import be.kdg.ipj3.platform.backend.lobby.lobby.application.messaging.LobbyMessageEventHandler;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.lobby.lobby.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.stereotype.Component;

import static io.lettuce.core.pubsub.PubSubOutput.Type.message;

@Component
public class RabbitMQLobbyMessageConsumer {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQLobbyMessageConsumer.class);
    private final LobbyMessageEventHandler handler;
    private final MessageConverter messageConverter;

    public RabbitMQLobbyMessageConsumer(
            LobbyMessageEventHandler handler,
            MessageConverter messageConverter) {
        this.handler = handler;
        this.messageConverter = messageConverter;
    }

    @RabbitListener(queues = RabbitMQConstants.LOBBY_QUEUE_NAME)
    void onLobbyEventReceived(Message message) {
        log.debug("Received lobby message: {}", message);

        var payload = messageConverter.fromMessage(message);

        try {
            switch (payload) {
                case GameMatchCreatedMessage msg -> {
                    this.onMatchCreatedMessage((GameMatchCreatedMessage) payload);
                }
                case GameMatchCreationErrorMessage msg -> {
                    this.onMatchCreationErrorMessage((GameMatchCreationErrorMessage) payload);
                }
                case GameFinishedMessage msg -> {
                    this.onMatchFinishedMessage((GameFinishedMessage) payload);
                }
                case GameMatchIntegrityMessage msg -> {
                    this.onMatchIntegrityMessage((GameMatchIntegrityMessage) payload);
                }
                default -> {
                    log.error("Unknown message type: {}", payload.getClass().getName());
                }
            }
        } catch (Exception e) {
            log.error("Error handling lobby message: {}", payload, e);
        }
    }

    private void onMatchCreatedMessage(GameMatchCreatedMessage message) {
        log.info("Received GameMatchCreatedMessage: {}", message);
        handler.handleMatchCreated(
                new LobbyId(message.lobbyId()),
                new MatchId(message.matchId())
        );
    }

    private void onMatchCreationErrorMessage(GameMatchCreationErrorMessage message) {
        log.warn("Received GameMatchCreationErrorMessage: {}", message);
        handler.handleMatchCreationError(
                new LobbyId(message.lobbyId()),
                message.errorMessage()
        );
    }

    private void onMatchFinishedMessage(GameFinishedMessage message) {
        log.info("Received GameFinishedMessage: {}", message);
        handler.handleMatchFinished(
                new MatchId(message.matchId())
        );
    }

    private void onMatchIntegrityMessage(GameMatchIntegrityMessage message) {
        // Currently not handled in the lobby
        log.info("Received GameMatchIntegrityMessage: {}", message);
        handler.handleMatchIntegrityIssue(
                new MatchId(message.matchId()),
                message.hasIntegrityIssue(),
                message.integrityIssue()
        );
    }
}
