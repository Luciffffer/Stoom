package be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners.ServiceRegistration;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class RabbitMQAchievementPublisher implements AchievementPublisher {

    private static final Logger log = LoggerFactory.getLogger(RabbitMQAchievementPublisher.class);
    private final RabbitTemplate rabbitTemplate;

    public RabbitMQAchievementPublisher(final RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public void publishAchievementUnlocked(
            final AchievementId achievementName,
            final UserId userId
    ) {
        rabbitTemplate.convertAndSend(
                RabbitMQConstants.ACHIEVEMENT_EVENTS_EXCHANGE_NAME,
                "achievement.unlocked",
                new AchievementUnlockedMessage(
                        achievementName.value(),
                        userId.value(),
                        ServiceRegistration.getGameId(),
                        LocalDateTime.now()
                )
        );

        log.info("Published achievement unlocked event for achievement {} and user {}", achievementName.value(), userId.value());
    }

}
