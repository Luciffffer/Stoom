package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher;

import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchIntegrityEvent;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.messages.GameMatchIntegrityMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;


@Component
public class RabbitMQGameEventPublisher implements GameEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQGameEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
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

    public void publishAchievementUnlocked(AchievementUnlockedMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.ACHIEVEMENT_EVENTS_EXCHANGE_NAME,
                "achievement.unlocked",
                message
        );

        log.info("Published AchievementUnlocked event to RabbitMQ: {}", message);
    }

    @Override
    public void publishMatchCreationError(GameMatchCreationErrorMessage message) {
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME,
                "match.creation-error",
                message
        );

        log.info("Published GameMatchCreationError event to RabbitMQ: {}", message);
    }

    // --- Domain Event Propagators ---
    @TransactionalEventListener
    public void onMatchIntegrityEvent(MatchIntegrityEvent event) {
        var message = new GameMatchIntegrityMessage(
                event.getMatchId().value(),
                event.getHasIntegrityViolation(),
                event.getIntegrityViolation()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConstants.GAME_EVENTS_EXCHANGE_NAME, // exchange
                "match.integrity.violation",
                message
        );

        log.info("Published GameMatchIntegrity event to RabbitMQ: {}", message);
    }
}