package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Color;

public record MatchResult(
        Color winner,
        TerminationReason reason
) {
    public static MatchResult winner(Color winner, TerminationReason reason) {
        return new MatchResult(winner, reason);
    }

    public static MatchResult draw(TerminationReason reason) {
        return new MatchResult(null, reason);
    }

    public boolean isDraw() {
        return winner == null;
    }
}
