package be.kdg.ipj3.chess.backend.web.api.match.dto;

import be.kdg.ipj3.chess.backend.application.match.query.MatchReviewDto;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.web.socket.dto.MoveRecordDto;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record MatchReviewResponse(
        UUID matchId,
        MatchResult matchResult,
        PlayerDto whitePlayer,
        PlayerDto blackPlayer,
        Color yourColor,
        Instant startedAt,
        Instant endedAt,
        List<MoveRecordDto> moveHistory
) {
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

    public static MatchReviewResponse fromQueryDto(MatchReviewDto queryDto) {
        return new MatchReviewResponse(
                queryDto.matchId().value(),
                queryDto.matchResult(),
                new PlayerDto(
                        queryDto.whitePlayer().displayName(),
                        queryDto.whitePlayer().profilePictureUrl() == null ? null : queryDto.whitePlayer().profilePictureUrl().toString(),
                        queryDto.whitePlayer().isAi(),
                        queryDto.whitePlayer().elo(),
                        queryDto.whitePlayer().timeLeftSeconds(),
                        queryDto.whitePlayer().startingElo(),
                        queryDto.whitePlayer().eloDelta()
                ),
                new PlayerDto(
                        queryDto.blackPlayer().displayName(),
                        queryDto.blackPlayer().profilePictureUrl() == null ? null : queryDto.blackPlayer().profilePictureUrl().toString(),
                        queryDto.blackPlayer().isAi(),
                        queryDto.blackPlayer().elo(),
                        queryDto.blackPlayer().timeLeftSeconds(),
                        queryDto.blackPlayer().startingElo(),
                        queryDto.blackPlayer().eloDelta()
                ),
                queryDto.yourColor(),
                queryDto.startedAt(),
                queryDto.endedAt(),
                queryDto.moveHistory().stream()
                        .map(MoveRecordDto::fromDomain)
                        .toList()
        );
    }
}
