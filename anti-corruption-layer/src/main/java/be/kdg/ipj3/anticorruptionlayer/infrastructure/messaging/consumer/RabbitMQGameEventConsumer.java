package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.consumer;

import be.kdg.ipj3.anticorruptionlayer.application.messaging.GameEventHandler;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Color;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.*;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RabbitMQGameEventConsumer {

    private static final Logger log = LogManager.getLogger(RabbitMQGameEventConsumer.class);
    private final GameEventHandler gameEventHandler;

    @Value("${service.platform.registration.baseUrl}")
    private String baseUrl;

    public RabbitMQGameEventConsumer(GameEventHandler gameEventHandler) {
        this.gameEventHandler = gameEventHandler;
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_REGISTERED_QUEUE)
    public void onGameRegisteredEventReceived(GameRegisteredMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.GAME_REGISTERED_QUEUE,
                    message
            );

            if (message.registrationId() == null || message.availableAchievements() == null) {
                log.error("Received incomplete or invalid data from message broker for game registration. Incompatible data identified.");
                return;
            }

            List<Achievement> achievements = message.availableAchievements().stream()
                    .map(dto -> new Achievement(
                            new AchievementId(dto.code()),
                            formatAchievementName(dto.code()),
                            dto.description(),
                            baseUrl + "/default-achievement.png"
                    ))
                    .toList();

            gameEventHandler.handleGameRegistered(
                    new GameRegistrationId(message.registrationId()),
                    message.timestamp(),
                    message.pictureUrl(),
                    achievements
            );
        } catch (Exception e) {
            log.error("Error processing game registration event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_CREATED_QUEUE)
    public void onGameCreatedEventReceived(GameCreatedMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.GAME_CREATED_QUEUE,
                    message
            );

            gameEventHandler.handleGameCreated(new MatchId(message.gameId()), new UserId(message.whitePlayerId()), new UserId(message.blackPlayerId()), message.timestamp());

        } catch (Exception e) {
            log.error("Error processing game created event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_UPDATED_QUEUE)
    public void onGameUpdatedEventReceived(GameUpdatedMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.GAME_UPDATED_QUEUE,
                    message
            );

            gameEventHandler.handleGameUpdated(new MatchId(message.gameId()), new UserId(message.whitePlayerId()), new UserId(message.blackPlayerId()), message.timestamp());

        } catch (Exception e) {
            log.error("Error processing game updated event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_MOVE_MADE_QUEUE)
    public void onGameMoveMadeEventReceived(MoveMadeMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.GAME_MOVE_MADE_QUEUE,
                    message
            );

            gameEventHandler.handleGameMoveMade(
                    new MatchId(message.gameId()),
                    new UserId(message.whitePlayerId()),
                    new UserId(message.blackPlayerId()),
                    message.timestamp()
            );

        } catch (Exception e) {
            log.error("Error processing game move made event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConstants.GAME_ENDED_QUEUE)
    public void onGameEndedEventReceived(GameEndedMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.GAME_ENDED_QUEUE,
                    message
            );
            gameEventHandler.handleGameEnded(new MatchId(message.gameId()), new UserId(message.whitePlayerId()), new UserId(message.blackPlayerId()), message.endReason(), message.winner(), message.totalMoves(), message.messageType(), message.timestamp());
        } catch (Exception e) {
            log.error("Error processing game ended event: {}", e.getMessage(), e);
        }
    }

    @RabbitListener(queues = RabbitMQConstants.ACHIEVEMENT_ACQUIRED_QUEUE)
    public void onAchievementAcquiredEventReceived(AchievementAcquiredMessage message) {
        try {
            log.info("RabbitMQ: Received a message on queue {}: {}",
                    RabbitMQConstants.ACHIEVEMENT_ACQUIRED_QUEUE,
                    message
            );

            gameEventHandler.handleAchievementAcquired(
                    new MatchId(message.gameId()),
                    new UserId(message.playerId()),
                    message.playerName(),
                    new AchievementId(message.achievementType()),
                    message.achievementDescription(),
                    message.messageType(),
                    message.timestamp());
        } catch (Exception e) {
            log.error("Error processing achievement acquired event: {}", e.getMessage(), e);
        }
    }


    private static String formatAchievementName(String code) {
        String rawCode = code.replace("_", " ").toLowerCase();
        return rawCode.substring(0, 1).toUpperCase() + rawCode.substring(1);
    }
}