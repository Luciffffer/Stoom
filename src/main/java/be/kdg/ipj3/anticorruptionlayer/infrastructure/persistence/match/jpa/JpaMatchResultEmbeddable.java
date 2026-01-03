package be.kdg.ipj3.anticorruptionlayer.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.anticorruptionlayer.domain.match.Color;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchResult;
import be.kdg.ipj3.anticorruptionlayer.domain.match.TerminationReason;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import jakarta.persistence.*;

import java.util.UUID;

@Embeddable
public class JpaMatchResultEmbeddable {

    @Enumerated(EnumType.STRING)
    private Color winner;

    @Enumerated(EnumType.STRING)
    private TerminationReason reason;

    protected JpaMatchResultEmbeddable() {
    } // For JPA

    public JpaMatchResultEmbeddable(
            final Color winner,
            final TerminationReason reason
    ) {
        this.winner = winner;
        this.reason = reason;
    }

    // Getters and Setters

    public Color getWinner() {
        return winner;
    }

    public void setWinner(Color winner) {
        this.winner = winner;
    }

    public TerminationReason getReason() {
        return reason;
    }

    public void setReason(TerminationReason reason) {
        this.reason = reason;
    }

    // Mapping methods

    public static JpaMatchResultEmbeddable fromDomain(final MatchResult result) {
        return new JpaMatchResultEmbeddable(
                result.winner(),
                result.reason()
        );
    }

    public MatchResult toDomain() {
        return new MatchResult(
                this.winner,
                this.reason
        );
    }

}
