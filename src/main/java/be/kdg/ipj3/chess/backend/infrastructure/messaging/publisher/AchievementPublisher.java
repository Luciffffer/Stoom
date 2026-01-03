package be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

public interface AchievementPublisher {
    void publishAchievementUnlocked(AchievementId achievementId, UserId userId);
}
