package be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;

import java.time.LocalDateTime;

public class AchievementAssignment {
    private final AchievementId achievementId;
    private final GameId gameId;
    private final UserId userId;
    private final LocalDateTime unlockedAt;

    public AchievementAssignment(AchievementId achievementId, GameId gameId, UserId userId, LocalDateTime unlockedAt) {
        this.achievementId = achievementId;
        this.gameId = gameId;
        this.userId = userId;
        this.unlockedAt = unlockedAt;
    }

    public AchievementId getAchievementId() { return achievementId; }
    public GameId getGameId() { return gameId;}
    public LocalDateTime getUnlockedAt() { return unlockedAt; }
    public UserId getUserId() { return userId; }
}
