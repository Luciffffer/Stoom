package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;

import java.time.LocalDateTime;

public record UserAchievementDto(
        String achievementId,
        String gameId,
        String name,
        String description,
        String iconPath,
        LocalDateTime unlockedAt
) {
    public static UserAchievementDto from(
            AchievementAssignment assignment,
            Achievement achievement
    ) {
        return new UserAchievementDto(
                assignment.getAchievementId().value(),
                assignment.getGameId().value(),
                achievement.name(),
                achievement.description(),
                achievement.iconPath(),
                assignment.getUnlockedAt()
        );
    }
}
