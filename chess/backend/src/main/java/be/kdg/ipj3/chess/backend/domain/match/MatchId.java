package be.kdg.ipj3.chess.backend.domain.match;

import java.util.UUID;

public record MatchId(
        UUID value
) {
    public static MatchId create() {
        return new MatchId(UUID.randomUUID());
    }
}
