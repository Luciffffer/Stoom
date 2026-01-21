package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.match.MatchStatus;
import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;

public interface GameStatusEvaluator {
    /**
     * Returns the new status of the match based on the board state.
     */
    BoardState evaluate(Board board, Color nextToMove);

    enum BoardState {
        ACTIVE,
        CHECK,
        CHECKMATE,
        STALEMATE,
        DRAW_INSUFFICIENT_MATERIAL,
        DRAW_FIFTY_MOVE_RULE
    }
}
