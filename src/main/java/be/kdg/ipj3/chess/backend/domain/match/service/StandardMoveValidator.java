package be.kdg.ipj3.chess.backend.domain.match.service;

import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.match.board.*;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StandardMoveValidator implements MoveValidator {

    private final PieceMoveValidator pieceMoveValidator;
    private final AttackDetectionService attackDetectionService;

    public StandardMoveValidator(
            final PieceMoveValidator pieceMoveValidator,
            final AttackDetectionService attackDetectionService
    ) {
        this.pieceMoveValidator = pieceMoveValidator;
        this.attackDetectionService = attackDetectionService;
    }

    @Override
    public void validate(Board board, Move move, Color turnColor) {
        validatePseudoLegal(board, move, turnColor);
        validateLegal(board, move, turnColor);
    }

    @Override
    public void validatePseudoLegal(Board board, Move move, Color turnColor) {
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
            case PAWN -> pieceMoveValidator.validatePawn(board, move, piece);
            case KNIGHT -> pieceMoveValidator.validateKnight(move);
            case ROOK -> pieceMoveValidator.validateRook(board, move);
            case BISHOP -> pieceMoveValidator.validateBishop(board, move);
            case QUEEN -> pieceMoveValidator.validateQueen(board, move);
            case KING -> pieceMoveValidator.validateKing(board, move, piece);
        }

        // 3: Castling
        if (piece.type() == Piece.PieceType.KING &&
                Math.abs((move.from().index() / 8) - (move.to().index() / 8)) == 2) {
            validateCastling(board, move, piece);
        }
    }

    public void validateLegal(Board board, Move move, Color turnColor) {
        // 4: Safety Check
        // Apply the move to a temporary board to ensure the King is not left in check
        Board postMoveBoard = board.apply(move);
        if (attackDetectionService.isKingInCheck(postMoveBoard, turnColor)) {
            throw new IllegalMoveException("King is in check.");
        }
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
        if (attackDetectionService.isSquareAttacked(board, move.from(), king.color().opposite())) {
            throw new IllegalMoveException("Cannot castle while in check.");
        }

        // The square crossed over
        Square crossSquare = path.getFirst();
        if (attackDetectionService.isSquareAttacked(board, crossSquare, king.color().opposite())) {
            throw new IllegalMoveException("Cannot castle through check.");
        }
    }

}
