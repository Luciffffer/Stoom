package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;

import java.time.Instant;
import java.util.List;

public record MatchReviewDto(
        MatchId matchId,
        MatchResult matchResult,
        PlayerDto whitePlayer,
        PlayerDto blackPlayer,
        Color yourColor,
        Instant startedAt,
        Instant endedAt,
        List<MoveRecord> moveHistory
) {
}
