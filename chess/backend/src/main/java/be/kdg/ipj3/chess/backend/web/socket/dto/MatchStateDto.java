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
        MoveRecordDto lastMove,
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
                        view.whitePlayer().elo(),
                        view.whitePlayer().timeLeftSeconds(),
                        view.whitePlayer().startingElo(),
                        view.whitePlayer().eloDelta()
                ),
                new PlayerDto(
                        view.blackPlayer().displayName(),
                        view.blackPlayer().profilePictureUrl() == null ? null : view.blackPlayer().profilePictureUrl().toString(),
                        view.blackPlayer().isAi(),
                        view.blackPlayer().elo(),
                        view.blackPlayer().timeLeftSeconds(),
                        view.blackPlayer().startingElo(),
                        view.blackPlayer().eloDelta()
                ),
                view.lastMove() != null ? MoveRecordDto.fromDomain(view.lastMove()) : null,
                view.deadlineForNextMove(),
                view.moveNumber()
        );
    }

    public record PlayerDto(
            String displayName,
            String profilePictureUrl,
            boolean isAi,
            int elo,
            long secondsLeft,
            Integer startingElo,
            Integer eloDelta
    ) {
    }

    public record MoveDto(
            String from,
            String to,
            String promotion
    ) {
    }
}
