package be.kdg.ipj3.anticorruptionlayer.domain.match;


public record MatchResult(
        Color winner,
        TerminationReason reason
) {
    public static MatchResult winner(Color winner) {
        return new MatchResult(winner, TerminationReason.CHECKMATE);
    }

    public static MatchResult draw() {
        return new MatchResult(null, TerminationReason.DRAW);
    }

    public boolean isDraw() {
        return reason == TerminationReason.DRAW;
    }
}
