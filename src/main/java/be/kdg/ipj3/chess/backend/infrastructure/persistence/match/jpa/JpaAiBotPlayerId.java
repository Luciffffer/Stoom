package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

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

}
