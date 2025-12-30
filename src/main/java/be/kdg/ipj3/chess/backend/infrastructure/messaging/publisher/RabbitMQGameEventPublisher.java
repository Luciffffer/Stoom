package be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.RabbitMQConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;


@Component
public class RabbitMQGameEventPublisher implements GameEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQGameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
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
    public void onMatchFinished(MatchFinishedEvent event) {
        var message = new GameFinishedMessage(
                "lol",
                event.getMatchId().value(),
                event.getOccurredOn(),
                new GameFinishedMessage.Game(
                    "blitz-chess",
                    "Blitz Chess",
                        List.of("strategy")
                ),
                null,
                null,
                null
        );

        publishGameFinished(message);
    }

}
