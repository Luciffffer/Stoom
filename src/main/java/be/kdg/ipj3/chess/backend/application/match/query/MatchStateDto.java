package be.kdg.ipj3.chess.backend.application.match.query;

import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;

import java.time.Instant;

public record MatchStateDto(
    MatchId matchId,
    String fen,
    MatchStatus status,
    MatchResult matchResult,
    PlayerDto whitePlayer,
    PlayerDto blackPlayer,
    MoveRecord lastMove,
    Instant deadlineForNextMove,
    int moveNumber
) {
}
