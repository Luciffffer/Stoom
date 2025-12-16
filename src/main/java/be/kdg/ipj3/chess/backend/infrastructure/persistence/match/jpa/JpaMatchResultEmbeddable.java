package be.kdg.ipj3.chess.backend.infrastructure.persistence.match.jpa;

import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.TerminationReason;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public class JpaMatchResultEmbeddable {

    @Enumerated(EnumType.STRING)
    private Color winner;

    @Enumerated(EnumType.STRING)
    private TerminationReason reason;

    protected JpaMatchResultEmbeddable() { } // For JPA

    public JpaMatchResultEmbeddable(
            final Color winner,
            final TerminationReason reason
    ) {
        this.winner = winner;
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
