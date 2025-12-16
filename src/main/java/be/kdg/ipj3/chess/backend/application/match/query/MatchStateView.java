package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.net.URI;

public record MatchStateView(
    MatchId matchId,
    String fen,
    MatchStatus status,
    MatchResult matchResult,
    PlayerView whitePlayer,
    PlayerView blackPlayer
) {
    public record PlayerView(
            String id,
            String displayName,
            URI profilePictureUrl,
            boolean isAi,
            long timeLeftSeconds
    ) { }
}
