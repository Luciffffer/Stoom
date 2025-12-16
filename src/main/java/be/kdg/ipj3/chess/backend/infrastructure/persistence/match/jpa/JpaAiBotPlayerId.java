package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.Objects;
import java.util.UUID;

@Embeddable
public class JpaAiBotPlayerId {

    @Column(nullable = false, name = "match_id")
    private UUID matchId;

    @Column(nullable = false, name = "ai_bot_id")
    private String aiBotId;

    protected JpaAiBotPlayerId() {} // For JPA

    public JpaAiBotPlayerId(String aiBotId) {
        this.aiBotId = aiBotId;
    }

    // Setters
    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
    }

    // Getters
    public String getAiBotId() {
        return aiBotId;
    }

    // Equals and HashCode

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        JpaAiBotPlayerId that = (JpaAiBotPlayerId) o;
        return Objects.equals(matchId, that.matchId) && Objects.equals(aiBotId, that.aiBotId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(matchId, aiBotId);
    }
}
