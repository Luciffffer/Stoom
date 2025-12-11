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
        KING;

        public static PieceType fromString(String value) {
            if (value == null) {
                return null;
            }

            return switch (value.toUpperCase()) {
                case "PAWN" -> PAWN;
                case "KNIGHT" -> KNIGHT;
                case "BISHOP" -> BISHOP;
                case "ROOK" -> ROOK;
                case "QUEEN" -> QUEEN;
                case "KING" -> KING;
                default -> throw new IllegalArgumentException("Unknown piece type: " + value);
            };
        }
    }
}
