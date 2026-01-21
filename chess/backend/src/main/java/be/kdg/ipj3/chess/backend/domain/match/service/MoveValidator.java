package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

public interface MoveValidator {
    /**
     * Checks if a move is pseudo-legal (i.e., follows piece movement rules) on the given board for the specified color.
     * Throws IllegalMoveException if the move is not pseudo-legal.
     */
    void validatePseudoLegal(Board board, Move move, Color turnColor);

    /**
     * Checks if a move is fully legal (i.e., does not leave own king in check) on the given board for the specified color.
     * Throws IllegalMoveException if the move is not legal.
     */
    void validateLegal(Board board, Move move, Color turnColor);

    /**
     * Checks if a move is legal (i.e., does not leave own king in check) on the given board for the specified color.
     * Throws IllegalMoveException if the move is not legal.
     */
    void validate(Board board, Move move, Color turnColor);

}
