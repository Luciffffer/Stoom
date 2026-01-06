package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.application.applicationevents.AchievementUnlockedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Color;
import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.events.MatchIntegrityEvent;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.messages.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Component
public class RabbitMQGameEventPublisher implements GameEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(RabbitMQGameEventPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    @Value("${service.platform.registration.gameId}")
    private String gameId;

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

    @TransactionalEventListener
    public void onMatchFinishedEvent(MatchFinishedEvent event) {
        var message = new GameFinishedMessage(
                "game.finished",
                event.getMatchId().value(),
                event.getOccurredOn(),
                new GameFinishedMessage.Game(
                        gameId,
                        GameRegistrationService.getInitialGameSpecs().title(),
                        GameRegistrationService.getInitialGameSpecs().categories()),
                buildUserResults(event),
                LocalDateTime.ofInstant(event.getStartTime(), java.time.ZoneId.systemDefault()),
                LocalDateTime.ofInstant(event.getEndTime(), java.time.ZoneId.systemDefault())
        );
        publishGameFinished(message);
    }

    // Application Event Propagators

    @TransactionalEventListener
    public void onAchievementUnlockedEvent(AchievementUnlockedEvent event) {

        var message = new AchievementUnlockedMessage(
                event.achievementId().value(),
                event.userId().value(),
                this.gameId,
                event.unlockedAt().toLocalDateTime());

        publishAchievementUnlocked(message);
    }


    // --- Helpers ---

    private List<GameFinishedMessage.UserResult> buildUserResults(MatchFinishedEvent event) {
        var results = new ArrayList<GameFinishedMessage.UserResult>();

        if (event.getResult() == null) {
            log.warn("MatchFinishedEvent for match {} has no result. Defaulting to draw logic.", event.getMatchId());
        }

        var isDraw = event.getResult() != null && event.getResult().isDraw();

        // White player result
        String result = "draw";

        if (event.getWhitePlayerId() != null) {

            if (!isDraw && event.getResult() != null) {
                if (event.getResult().winner() == Color.WHITE) {
                    result = "win";
                } else {
                    result = "lose";
                }
            }

            results.add(new GameFinishedMessage.UserResult(
                    new GameFinishedMessage.User(event.getWhitePlayerId().value()),
                    result
            ));
        }

        // Black player result
        result = "draw";

        if (event.getBlackPlayerId() != null) {
            if (!isDraw && event.getResult() != null) {
                if (event.getResult().winner() == Color.BLACK) {
                    result = "win";
                } else {
                    result = "lose";
                }
            }

            results.add(new GameFinishedMessage.UserResult(
                    new GameFinishedMessage.User(event.getBlackPlayerId().value()),
                    result
            ));
        }

        return results;
    }
}