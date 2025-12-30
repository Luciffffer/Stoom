package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.match.board.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PieceMoveValidator {

    public void validatePawn(Board board, Move move, Piece pawn) {
        int direction = pawn.isWhite() ? 1 : -1; // White moves up (+), Black moves down (-)
        int fromRank = move.from().index() % 8;
        int toRank = move.to().index() % 8;
        int rankDiff = toRank - fromRank;
        int colDiff = Math.abs((move.from().index() / 8) - (move.to().index() / 8));

        // Forward Movement (Non-capture)
        if (colDiff == 0) {
            if (board.getPieceAt(move.to()).isPresent()) {
                throw new IllegalMoveException("Pawn cannot push through a piece.");
            }

            // Single Step
            if (rankDiff == direction) {
                return;
            }

            // Double Step (Only from starting rank)
            int startRank = pawn.isWhite() ? 1 : 6;
            if (fromRank == startRank && rankDiff == 2 * direction) {
                // Check intermediate square
                Square intermediate = Square.fromIndex(move.from().index() + (direction));
                if (board.getPieceAt(intermediate).isPresent()) {
                    throw new IllegalMoveException("Pawn path is blocked.");
                }
                return;
            }
        }

        // Capture Movement (Diagonal)
        else if (colDiff == 1 && rankDiff == direction) {
            // Normal Capture
            if (board.hasPiece(move.to(), pawn.color().opposite())) {
                return;
            }
            // En Passant Capture
            if (move.to().equals(board.getEnPassantTarget())) {
                return;
            }
        }

        throw new IllegalMoveException("Invalid Pawn move.");
    }

    public void validateKnight(Move move) {
        int dCol = Math.abs((move.from().index() % 8) - (move.to().index() % 8));
        int dRow = Math.abs((move.from().index() / 8) - (move.to().index() / 8));

        if (!((dCol == 1 && dRow == 2) || (dCol == 2 && dRow == 1))) {
            throw new IllegalMoveException("Invalid Knight pattern.");
        }
    }

    public void validateBishop(Board board, Move move) {
        if (!ChessGeometry.isDiagonal(move)) {
            throw new IllegalMoveException("Bishop must move diagonally.");
        }
        validatePathClear(board, move);
    }

    public void validateRook(Board board, Move move) {
        if (!ChessGeometry.isStraight(move)) {
            throw new IllegalMoveException("Rook must move straight.");
        }
        validatePathClear(board, move);
    }

    public void validateQueen(Board board, Move move) {
        if (!ChessGeometry.isDiagonal(move) && !ChessGeometry.isStraight(move)) {
            throw new IllegalMoveException("Queen must move straight or diagonally.");
        }
        validatePathClear(board, move);
    }

    public void validateKing(Board board, Move move, Piece king) {
        int dCol = Math.abs((move.from().index() / 8) - (move.to().index() / 8));
        int dRow = Math.abs((move.from().index() % 8) - (move.to().index() % 8));

        // Standard Move (1 square)
        if (dCol <= 1 && dRow <= 1) {
            return;
        }

        // Castling (2 squares horizontal)
        if (dRow == 0 && dCol == 2) {
//            validateCastling(board, move, king);
            // Castling check part of move validator (not here)
            return;
        }

        throw new IllegalMoveException("Invalid King move.");
    }

    // --- Helper Methods ---

    private void validatePathClear(Board board, Move move) {
        List<Square> path = ChessGeometry.getPathBetween(move.from(), move.to());
        for (Square s : path) {
            if (board.getPieceAt(s).isPresent()) {
                throw new IllegalMoveException("Path is blocked by " + s);
            }
        }
    }

}
