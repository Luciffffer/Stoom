package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;

import java.net.URI;

public record MatchStateView(
    MatchId matchId,
    String fen,
    String status,
    PlayerView whitePlayer,
    PlayerView blackPlayer
) {
    public record PlayerView(
            String displayName,
            URI profilePictureUrl,
            boolean isAi,
            long timeLeftSeconds
    ) { }
}
