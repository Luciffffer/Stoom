package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAchievementEntityId {
    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "achievement_id", nullable = false)
    private String achievementId;

    protected JpaAchievementEntityId() { } // For JPA

    public JpaAchievementEntityId(String achievementId) {
        this.achievementId = achievementId;
    }

    // Setters

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    // Getters

    public String getAchievementId() {
        return achievementId;
    }

    // Equals and hashcode

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        JpaAchievementEntityId that = (JpaAchievementEntityId) o;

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
