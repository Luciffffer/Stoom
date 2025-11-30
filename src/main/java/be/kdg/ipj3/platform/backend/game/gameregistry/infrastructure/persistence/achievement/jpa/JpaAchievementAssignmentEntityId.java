package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAchievementAssignmentEntityId {
    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "achievement_id", nullable = false)
    private String achievementId;

    protected JpaAchievementAssignmentEntityId() { } // For JPA

    public JpaAchievementAssignmentEntityId(String achievementId, String gameId) {
        this.gameId = gameId;
        this.achievementId = achievementId;
    }

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    public String getAchievementId() {
        return achievementId;
    }

    public String getGameId() { return gameId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        JpaAchievementAssignmentEntityId that = (JpaAchievementAssignmentEntityId) o;

        if (!gameId.equals(that.gameId)) return false;
        return achievementId.equals(that.achievementId);
    }

    @Override
    public int hashCode() {
        int result = gameId.hashCode();
        result = 31 * result + achievementId.hashCode();
        return result;
    }
}
