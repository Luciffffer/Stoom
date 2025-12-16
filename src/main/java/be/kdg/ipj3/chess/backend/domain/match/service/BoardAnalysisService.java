package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;

import java.util.Optional;

public interface BoardAnalysisService {
    boolean isSquareAttacked(Board board, Square target, Color attackerColor);
    Optional<Square> findKing(Board board, Color color);
    boolean isKingInCheck(Board board, Color color);
}
