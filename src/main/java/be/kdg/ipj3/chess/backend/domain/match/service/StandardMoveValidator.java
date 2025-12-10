package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.match.board.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StandardMoveValidator implements MoveValidator {

    @Override
    public void validate(Board board, Move move, Color turnColor) {
        // 1: Basic Static Checks
        if (move.from().equals(move.to())) {
            throw new IllegalMoveException("Source and destination cannot be the same.");
        }

        Piece piece = board.getPieceAt(move.from())
                .orElseThrow(() -> new IllegalMoveException("No piece at start square " + move.from()));

        if (piece.color() != turnColor) {
            throw new IllegalMoveException("It is " + turnColor + "'s turn, but you moved " + piece.color());
        }

        if (board.hasPiece(move.to(), turnColor)) {
            throw new IllegalMoveException("Cannot capture your own piece.");
        }

        // 2: Geometry checks & piece-specific rules
        switch (piece.type()) {
            case PAWN -> validatePawn(board, move, piece);
            case KNIGHT -> validateKnight(move);
            case ROOK -> validateRook(board, move);
            case BISHOP -> validateBishop(board, move);
            case QUEEN -> validateQueen(board, move);
            case KING -> validateKing(board, move, piece);
        }

        // 3: Safety Check
        // Apply the move to a temporary board to ensure the King is not left in check
        Board postMoveBoard = board.apply(move);
        if (isKingInCheck(postMoveBoard, turnColor)) {
            throw new IllegalMoveException("King is in check.");
        }
    }

    // --- Piece Specific Logic ---

    private void validatePawn(Board board, Move move, Piece pawn) {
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

    private void validateKnight(Move move) {
        int dCol = Math.abs((move.from().index() % 8) - (move.to().index() % 8));
        int dRow = Math.abs((move.from().index() / 8) - (move.to().index() / 8));

        if (!((dCol == 1 && dRow == 2) || (dCol == 2 && dRow == 1))) {
            throw new IllegalMoveException("Invalid Knight pattern.");
        }
    }

    private void validateBishop(Board board, Move move) {
        if (!ChessGeometry.isDiagonal(move)) {
            throw new IllegalMoveException("Bishop must move diagonally.");
        }
        validatePathClear(board, move);
    }

    private void validateRook(Board board, Move move) {
        if (!ChessGeometry.isStraight(move)) {
            throw new IllegalMoveException("Rook must move straight.");
        }
        validatePathClear(board, move);
    }

    private void validateQueen(Board board, Move move) {
        if (!ChessGeometry.isDiagonal(move) && !ChessGeometry.isStraight(move)) {
            throw new IllegalMoveException("Queen must move straight or diagonally.");
        }
        validatePathClear(board, move);
    }

    private void validateKing(Board board, Move move, Piece king) {
        int dCol = Math.abs((move.from().index() / 8) - (move.to().index() / 8));
        int dRow = Math.abs((move.from().index() % 8) - (move.to().index() % 8));

        // Standard Move (1 square)
        if (dCol <= 1 && dRow <= 1) {
            return;
        }

        // Castling (2 squares horizontal)
        if (dRow == 0 && dCol == 2) {
            validateCastling(board, move, king);
            return;
        }

        throw new IllegalMoveException("Invalid King move.");
    }

    // --- Castling Logic ---

    private void validateCastling(Board board, Move move, Piece king) {
        // 1: Check Castling Rights (Has King/Rook moved?)
        boolean isKingSide = move.to().index() > move.from().index();
        CastlingRights rights = board.getCastlingRights();

        boolean hasRight = king.isWhite()
                ? (isKingSide ? rights.canWhiteCastleKingSide() : rights.canWhiteCastleQueenSide())
                : (isKingSide ? rights.canBlackCastleKingSide() : rights.canBlackCastleQueenSide());

        if (!hasRight) {
            throw new IllegalMoveException("Castling rights lost.");
        }

        // 2: Check Path (Must be empty)
        Square rookSquare = isKingSide
                ? (king.isWhite() ? Square.H1 : Square.H8)
                : (king.isWhite() ? Square.A1 : Square.A8);
        List<Square> path = ChessGeometry.getPathBetween(move.from(), rookSquare);
        for (Square s : path) {
            if (board.getPieceAt(s).isPresent()) {
                throw new IllegalMoveException("Cannot castle through pieces.");
            }
        }

        // 3: Check Safety (Cannot be in check, cross check, or end in check)
        // End-in-check is handled by the main validate() method's simulation
        if (isSquareAttacked(board, move.from(), king.color().opposite())) {
            throw new IllegalMoveException("Cannot castle while in check.");
        }

        // The square crossed over
        Square crossSquare = path.getFirst();
        if (isSquareAttacked(board, crossSquare, king.color().opposite())) {
            throw new IllegalMoveException("Cannot castle through check.");
        }
    }

    // --- Path Validation ---

    private void validatePathClear(Board board, Move move) {
        List<Square> path = ChessGeometry.getPathBetween(move.from(), move.to());
        for (Square s : path) {
            if (board.getPieceAt(s).isPresent()) {
                throw new IllegalMoveException("Path is blocked by " + s);
            }
        }
    }

    // --- Check / Attack Logic ---

    private boolean isKingInCheck(Board board, Color kingColor) {
        Square kingPos = findKing(board, kingColor);
        return isSquareAttacked(board, kingPos, kingColor.opposite());
    }

    private Square findKing(Board board, Color color) {
        for (int i = 0; i < 64; i++) {
            Square s = Square.fromIndex(i);
            Optional<Piece> p = board.getPieceAt(s);
            if (p.isPresent() && p.get().type() == Piece.PieceType.KING && p.get().color() == color) {
                return s;
            }
        }
        throw new IllegalStateException("Board is missing a " + color + " King!");
    }

    private boolean isSquareAttacked(Board board, Square target, Color attackerColor) {
        for (int i = 0; i < 64; i++) {
            Square s = Square.fromIndex(i);
            Optional<Piece> p = board.getPieceAt(s);

            if (p.isPresent() && p.get().color() == attackerColor) {
                if (canPieceAttackSquare(board, s, target, p.get())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean canPieceAttackSquare(Board board, Square from, Square target, Piece piece) {
        Move attackMove = new Move(from, target);

        try {
            switch (piece.type()) {
                case PAWN -> {
                    validatePawn(board, attackMove, piece);
                }
                case KNIGHT -> validateKnight(attackMove);
                case BISHOP -> validateBishop(board, attackMove);
                case ROOK -> validateRook(board, attackMove);
                case QUEEN -> validateQueen(board, attackMove);
                case KING -> {
                    int dCol = Math.abs((from.index() / 8) - (target.index() / 8));
                    int dRow = Math.abs((from.index() % 8) - (target.index() % 8));
                    if (dCol <= 1 && dRow <= 1) {
                        return true;
                    } else {
                        throw new IllegalMoveException("Invalid King pattern.");
                    }
                }
            }
            return true;
//            return switch (piece.type()) {
//                case PAWN -> {
//                    validatePawn(board, attackMove, piece);
//                }
//                case KNIGHT -> {
//                    int dCol = Math.abs((from.index() % 8) - (target.index() % 8));
//                    int dRow = Math.abs((from.index() / 8) - (target.index() / 8));
//                    yield (dCol == 1 && dRow == 2) || (dCol == 2 && dRow == 1);
//                }
//                case BISHOP -> ChessGeometry.isDiagonal(attackMove) && isPathClear(board, attackMove);
//                case ROOK -> ChessGeometry.isStraight(attackMove) && isPathClear(board, attackMove);
//                case QUEEN -> (ChessGeometry.isDiagonal(attackMove) || ChessGeometry.isStraight(attackMove))
//                        && isPathClear(board, attackMove);
//                case KING -> {
//                    int dCol = Math.abs((from.index() / 8) - (target.index() / 8));
//                    int dRow = Math.abs((from.index() % 8) - (target.index() % 8));
//                    yield dCol <= 1 && dRow <= 1;
//                }
//            };
        } catch (IllegalMoveException e) {
            return false;
        }
    }

    private boolean isPathClear(Board board, Move move) {
        List<Square> path = ChessGeometry.getPathBetween(move.from(), move.to());
        for (Square s : path) {
            if (board.getPieceAt(s).isPresent()) {
                return false;
            }
        }
        return true;
    }

}
