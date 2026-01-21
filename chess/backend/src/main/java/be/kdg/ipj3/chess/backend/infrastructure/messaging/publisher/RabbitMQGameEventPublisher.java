package be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.chess.backend.domain.match.TerminationReason;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.ServiceRegistration;
import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.messages.GameStartedMessage;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Component
public class RabbitMQGameEventPublisher implements GameEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQGameEventPublisher(final RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishGameStarted(GameStartedMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME,
            "game.started",
            message
        );

        log.info("Published GameStarted event to RabbitMQ: {}", message);
    }

    @Override
    public void publishGameFinished(GameFinishedMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME, // exchange
            "game.finished",
            message
        );

        log.info("Published GameFinished event to RabbitMQ: {}", message);
    }

    @Override
    public void publishMatchCreationError(GameMatchCreationErrorMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME, // exchange
            "match.creation.error",
            message
        );

        log.info("Published GameMatchCreationError event to RabbitMQ: {}", message);
    }

    @Override
    public void publishMatchCreated(GameMatchCreatedMessage message) {
        rabbitTemplate.convertAndSend(
            RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME, // exchange
            "match.created",
            message
        );

        log.info("Published GameMatchCreated event to RabbitMQ: {}", message);
    }

    // --- Domain Event Propagators ---

    @TransactionalEventListener
    public void onMatchStarted(MatchStartedEvent event) {
        log.info("MatchStartedEvent received for Match ID: {}", event.getMatchId());

        var specs = ServiceRegistration.getInitialGameSpecs();
        List<GameStartedMessage.UserWrapper> users = new ArrayList<>();

        // Get white player userId from event
        if (event.getWhitePlayerId() != null) {
            users.add(new GameStartedMessage.UserWrapper(
                    new GameStartedMessage.User(event.getWhitePlayerId().value())
            ));
        }

        // Get black player userId from event
        if (event.getBlackPlayerId() != null) {
            users.add(new GameStartedMessage.UserWrapper(
                    new GameStartedMessage.User(event.getBlackPlayerId().value())
            ));
        }

        var message = new GameStartedMessage(
                "game.started",
                event.getMatchId().value(),
                LocalDateTime.now(),
                new GameStartedMessage.Game(
                        ServiceRegistration.getGameId(),
                        specs.title(),
                        specs.categories()
                ),
                users
        );

        publishGameStarted(message);
    }

    @TransactionalEventListener
    public void onMatchFinished(MatchFinishedEvent event) {
        var message = new GameFinishedMessage(
                "game.finished",
                event.getMatchId().value(),
                event.getOccurredOn(),
                new GameFinishedMessage.Game(
                    ServiceRegistration.getGameId(),
                    ServiceRegistration.getInitialGameSpecs().title(),
                    ServiceRegistration.getInitialGameSpecs().categories()
                ),
                buildUserResults(event),
                LocalDateTime.ofInstant(event.getStartTime(), java.time.ZoneId.systemDefault()),
                LocalDateTime.ofInstant(event.getEndTime(), java.time.ZoneId.systemDefault())
        );

        publishGameFinished(message);
    }

    // --- Helpers ---

    private List<GameFinishedMessage.UserResult> buildUserResults(MatchFinishedEvent event) {
        var results = new ArrayList<GameFinishedMessage.UserResult>();

        var isDraw = event.getResult().isDraw();

        // White player result
        String result = "draw";

        if (event.getWhitePlayerData() != null) {

            if (!isDraw) {
                if (event.getResult().winner() == Color.WHITE) {
                    result = "win";
                } else if (event.getResult().reason() == TerminationReason.ABANDONMENT) {
                    result = "abandoned";
                } else {
                    result = "lose";
                }
            }

            results.add(new GameFinishedMessage.UserResult(
                    new GameFinishedMessage.User(event.getWhitePlayerData().playerId().value()),
                    result
            ));
        }

        // Black player result
        result = "draw";

        if (event.getBlackPlayerData() != null) {
            if (!isDraw) {
                if (event.getResult().winner() == Color.BLACK) {
                    result = "win";
                } else if (event.getResult().reason() == TerminationReason.ABANDONMENT) {
                    result = "abandoned";
                } else {
                    result = "lose";
                }
            }

            results.add(new GameFinishedMessage.UserResult(
                    new GameFinishedMessage.User(event.getBlackPlayerData().playerId().value()),
                    result
            ));
        }

        return results;
    }

}
