package be.kdg.ipj3.platform.backend.game.api.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;

import java.util.UUID;

public class AchievementAssignedEvent extends DomainEvent {

    private final UUID userId;
    private final String achievementId;
    private final String achievementName;
    private final String gameId;

    public AchievementAssignedEvent(
            final UUID userId,
            final String achievementId,
            final String achievementName,
            final String gameId) {
        super();
        this.userId = userId;
        this.achievementId = achievementId;
        this.achievementName = achievementName;
        this.gameId = gameId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getAchievementId() {
        return achievementId;
    }

    public String getAchievementName() {
        return achievementName;
    }

    public String getGameId() {
        return gameId;
    }
}
