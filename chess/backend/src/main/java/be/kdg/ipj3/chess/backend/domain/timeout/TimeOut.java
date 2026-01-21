package be.kdg.ipj3.chess.backend.domain.timeout;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;

import java.time.Instant;

public record TimeOut(
        MatchId matchId,
        Instant timeOutAt
) {
}
