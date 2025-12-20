package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;

import java.net.URI;

public record MatchStateDto(
    MatchId matchId,
    String fen,
    MatchStatus status,
    MatchResult matchResult,
    PlayerDto whitePlayer,
    PlayerDto blackPlayer
) {
    public record PlayerDto(
            String id,
            String displayName,
            URI profilePictureUrl,
            boolean isAi,
            long timeLeftSeconds
    ) { }
}
