package be.kdg.ipj3.chess.backend.domain.match.board;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Piece(
        Color color,
        PieceType type
) {
    public boolean isWhite() {
        return this.color == Color.WHITE;
    }

    public boolean isBlack() {
        return this.color == Color.BLACK;
    }

    public enum PieceType {
        PAWN,
        KNIGHT,
        BISHOP,
        ROOK,
        QUEEN,
        KING
    }
}
