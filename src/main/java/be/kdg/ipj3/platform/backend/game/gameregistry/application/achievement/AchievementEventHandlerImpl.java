package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;


import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.stereotype.Service;

@Service
public class AchievementEventHandlerImpl implements AchievementEventHandler{

    private static final Logger log = LogManager.getLogger(AchievementEventHandlerImpl.class);
    private final AchievementService achievementService;


    public AchievementEventHandlerImpl(AchievementService achievementService) {
        this.achievementService = achievementService;
    }

    @Override
    public void handleAchievementUnlocked(AchievementUnlockedMessage message) {
        try {
            achievementService.assignAchievement(
                    new AchievementId(message.achievementId()),
                    new GameId(message.gameId()),
                    new UserId(message.userId()),
                    message.unlockedAt()
            );
        } catch (Exception e) {
            log.warn("Cannot assign achievement:", e.getMessage());
            throw new AmqpRejectAndDontRequeueException("Processing failed", e);
        }
    }
}
