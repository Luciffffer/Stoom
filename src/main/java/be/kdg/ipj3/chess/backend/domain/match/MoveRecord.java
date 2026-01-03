package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.LastMove;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;

public class MoveRecord extends LastMove {
    private final int moveNumber;
    private final String fenSnapshot;
    private final boolean isCheck;
    private final boolean isCheckmate;

    public MoveRecord(
            // Basic movement
            Square from,
            Square to,
            Piece.PieceType pieceMoved,
            Color colorMoved,

            // For undo
            String previousFen,

            // Special moves
            Piece.PieceType capturedPiece,
            boolean isEnPassant,
            boolean isCastling,
            Piece.PieceType promotionPiece,

            // Additional info
            int moveNumber,
            String fenSnapshot,
            boolean isCheck,
            boolean isCheckmate
    ) {
        super(from, to, pieceMoved, colorMoved, previousFen, capturedPiece, isEnPassant, isCastling, promotionPiece);
        this.moveNumber = moveNumber;
        this.fenSnapshot = fenSnapshot;
        this.isCheck = isCheck;
        this.isCheckmate = isCheckmate;
    }

    public static MoveRecord fromLastMove(
            LastMove lastMove,
            int moveNumber,
            String fenSnapshot,
            boolean isCheck,
            boolean isCheckmate
    ) {
        return new MoveRecord(
                lastMove.getFrom(),
                lastMove.getTo(),
                lastMove.getPieceMoved(),
                lastMove.getColorMoved(),
                lastMove.getPreviousFen(),
                lastMove.getCapturedPiece(),
                lastMove.isEnPassant(),
                lastMove.isCastling(),
                lastMove.getPromotionPiece(),
                moveNumber,
                fenSnapshot,
                isCheck,
                isCheckmate
        );
    }

    // Getters

    public int getMoveNumber() {
        return moveNumber;
    }

    public String getFenSnapshot() {
        return fenSnapshot;
    }

    public boolean isCheck() {
        return isCheck;
    }

    public boolean isCheckmate() {
        return isCheckmate;
    }
}
