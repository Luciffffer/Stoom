package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

public interface MoveValidator {
    /**
     * Checks if a move is legal.
     * Throws IllegalMoveException if the move is not legal.
     */
    void validate(Board board, Move move, Color turnColor);
}
