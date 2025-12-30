package be.kdg.ipj3.chess.backend.web.socket.dto;

import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;

import java.time.Instant;
import java.util.UUID;

public record MatchStateDto(
        UUID matchId,
        String fen,
        MatchStatus status,
        MatchResult matchResult,
        PlayerDto whitePlayer,
        PlayerDto blackPlayer,
        MoveDto lastMove,
        Instant deadlineForNextMove,
        int moveNumber
) {
    public static MatchStateDto fromView(be.kdg.ipj3.chess.backend.application.match.query.MatchStateDto view) {
        return new MatchStateDto(
                view.matchId().value(),
                view.fen(),
                view.status(),
                view.matchResult(),
                new PlayerDto(
                        view.whitePlayer().displayName(),
                        view.whitePlayer().profilePictureUrl() == null ? null : view.whitePlayer().profilePictureUrl().toString(),
                        view.whitePlayer().isAi(),
                        view.whitePlayer().timeLeftSeconds()
                ),
                new PlayerDto(
                        view.blackPlayer().displayName(),
                        view.blackPlayer().profilePictureUrl() == null ? null : view.blackPlayer().profilePictureUrl().toString(),
                        view.blackPlayer().isAi(),
                        view.blackPlayer().timeLeftSeconds()
                ),
                view.lastMove() != null ? new MoveDto(
                        view.lastMove().from(),
                        view.lastMove().to(),
                        view.lastMove().promotionPieceType()
                ) : null,
                view.deadlineForNextMove(),
                view.moveNumber()
        );
    }

    public record PlayerDto(
            String displayName,
            String profilePictureUrl,
            boolean isAi,
            long secondsLeft
    ) {
    }

    public record MoveDto(
            String from,
            String to,
            String promotion
    ) {
    }
}
