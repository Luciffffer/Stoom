package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class JpaAiBotEntityId {
    @Column(name = "game_id", nullable = false)
    private String gameId;

    @Column(name = "ai_bot_id", nullable = false)
    private String aiBotId;

    protected JpaAiBotEntityId() { } // For JPA

    public JpaAiBotEntityId(String aiBotId) {
        this.aiBotId = aiBotId;
    }

    // Setters

    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    // Getters

    public String getAiBotId() {
        return aiBotId;
    }

    // Equals and hashcode

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        JpaAiBotEntityId that = (JpaAiBotEntityId) o;

        if (!gameId.equals(that.gameId))
            return false;
        return aiBotId.equals(that.aiBotId);
    }

    @Override
    public int hashCode() {
        int result = gameId.hashCode();
        result = 31 * result + aiBotId.hashCode();
        return result;
    }
}
