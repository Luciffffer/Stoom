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
                case "KNIGHT", "N" -> KNIGHT;
                case "BISHOP", "B" -> BISHOP;
                case "ROOK", "R" -> ROOK;
                case "QUEEN", "Q" -> QUEEN;
                case "KING" -> KING;
                default -> throw new IllegalArgumentException("Unknown piece type: " + value);
            };
        }
    }

    public char getFenSymbol() {
        return switch (this.type) {
            case PAWN -> this.isWhite() ? 'P' : 'p';
            case KNIGHT -> this.isWhite() ? 'N' : 'n';
            case BISHOP -> this.isWhite() ? 'B' : 'b';
            case ROOK -> this.isWhite() ? 'R' : 'r';
            case QUEEN -> this.isWhite() ? 'Q' : 'q';
            case KING -> this.isWhite() ? 'K' : 'k';
        };
    }

    public static Piece fromFenSymbol(char symbol) {
        return switch (symbol) {
            case 'P' -> new Piece(Color.WHITE, PieceType.PAWN);
            case 'p' -> new Piece(Color.BLACK, PieceType.PAWN);
            case 'N' -> new Piece(Color.WHITE, PieceType.KNIGHT);
            case 'n' -> new Piece(Color.BLACK, PieceType.KNIGHT);
            case 'B' -> new Piece(Color.WHITE, PieceType.BISHOP);
            case 'b' -> new Piece(Color.BLACK, PieceType.BISHOP);
            case 'R' -> new Piece(Color.WHITE, PieceType.ROOK);
            case 'r' -> new Piece(Color.BLACK, PieceType.ROOK);
            case 'Q' -> new Piece(Color.WHITE, PieceType.QUEEN);
            case 'q' -> new Piece(Color.BLACK, PieceType.QUEEN);
            case 'K' -> new Piece(Color.WHITE, PieceType.KING);
            case 'k' -> new Piece(Color.BLACK, PieceType.KING);
            default -> throw new IllegalArgumentException("Invalid FEN symbol: " + symbol);
        };
    }
}
