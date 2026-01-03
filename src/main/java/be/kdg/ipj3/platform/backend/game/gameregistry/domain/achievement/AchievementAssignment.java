package be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement;

import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.time.LocalDateTime;

public record AchievementAssignment(AchievementId achievementId, GameId gameId, UserId userId,
                                    LocalDateTime unlockedAt) {
}
