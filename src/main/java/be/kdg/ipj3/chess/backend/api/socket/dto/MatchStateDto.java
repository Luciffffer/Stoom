package be.kdg.ipj3.chess.backend.api.socket.dto;

import be.kdg.ipj3.chess.backend.application.match.query.MatchStateView;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

import java.util.UUID;

public record MatchStateDto(
        UUID matchId,
        String fen,
        MatchStatus status,
        MatchResult matchResult,
        PlayerDto whitePlayer,
        PlayerDto blackPlayer
) {
    public static MatchStateDto fromView(MatchStateView view) {
        return new MatchStateDto(
                view.matchId().value(),
                view.fen(),
                view.status(),
                view.matchResult(),
                new PlayerDto(
                        view.whitePlayer().displayName(),
                        view.whitePlayer().profilePictureUrl().toString(),
                        view.whitePlayer().isAi(),
                        view.whitePlayer().timeLeftSeconds()
                ),
                new PlayerDto(
                        view.blackPlayer().displayName(),
                        view.blackPlayer().profilePictureUrl().toString(),
                        view.blackPlayer().isAi(),
                        view.blackPlayer().timeLeftSeconds()
                )
        );
    }

    public record PlayerDto(
            String displayName,
            String profilePictureUrl,
            boolean isAi,
            long secondsLeft
    ) {
    }
}
