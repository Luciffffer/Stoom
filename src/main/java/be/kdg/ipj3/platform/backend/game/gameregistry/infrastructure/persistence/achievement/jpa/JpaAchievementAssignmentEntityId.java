package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.UUID;

@Embeddable
public class JpaAchievementAssignmentEntityId implements Serializable {
    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "achievement_id", nullable = false)
    private String achievementId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    protected JpaAchievementAssignmentEntityId() { } // For JPA

    public JpaAchievementAssignmentEntityId(String achievementId, String gameId, UUID userId) {
        this.gameId = gameId;
        this.achievementId = achievementId;
        this.userId = userId;
    }

    public String getAchievementId() {
        return achievementId;
    }

    public String getGameId() { return gameId; }

    public UUID getUserId() { return userId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        JpaAchievementAssignmentEntityId that = (JpaAchievementAssignmentEntityId) o;

        if (!gameId.equals(that.gameId)) return false;
        if (!achievementId.equals(that.achievementId)) return false;
        return userId.equals(that.userId);
    }

    @Override
    public int hashCode() {
        int result = gameId.hashCode();
        result = 31 * result + achievementId.hashCode();
        result = 31 * result + userId.hashCode();
        return result;
    }
}
