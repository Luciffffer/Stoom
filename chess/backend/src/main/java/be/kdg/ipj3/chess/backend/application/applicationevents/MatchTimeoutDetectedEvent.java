package be.kdg.ipj3.chess.backend.application.applicationevents;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;

public record MatchTimeoutDetectedEvent(
        MatchId matchId
) {
}
