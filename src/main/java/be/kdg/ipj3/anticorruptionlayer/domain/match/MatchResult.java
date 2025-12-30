package be.kdg.ipj3.anticorruptionlayer.domain.match;


public record MatchResult(
        UserId winner,
        TerminationReason reason
) {
    public static MatchResult winner(UserId winner, TerminationReason reason) {
        return new MatchResult(winner, reason);
    }

    public static MatchResult draw(TerminationReason reason) {
        return new MatchResult(null, reason);
    }
}
