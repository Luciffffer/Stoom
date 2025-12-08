package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.util.UUID;

@Embeddable
public class JpaHumanPlayerId {

    @Column(nullable = false, name = "match_id")
    private UUID matchId;

    @Column(nullable = false, name = "user_id")
    private UUID userId;

    protected JpaHumanPlayerId() { } // For JPA

    public JpaHumanPlayerId(UUID userId) {
        this.userId = userId;
    }

    // Setters

    public void setMatchId(UUID matchId) {
        this.matchId = matchId;
    }

    // Getters

    public UUID getUserId() {
        return userId;
    }

}
