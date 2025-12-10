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

    public boolean isPatternValid(Move move) {
        var fileDiff = Math.abs(move.to().getFile() - move.from().getFile());
        var rankDiff = Math.abs(move.to().getRank() - move.from().getRank());

        return switch (this.type) {
            case PAWN -> true; // Handled separately due to complexity
            case KNIGHT -> (fileDiff == 2 && rankDiff == 1) || (fileDiff == 1 && rankDiff == 2);
            case BISHOP -> fileDiff == rankDiff;
            case ROOK -> fileDiff == 0 || rankDiff == 0;
            case QUEEN -> fileDiff == rankDiff || fileDiff == 0 || rankDiff == 0;
            case KING -> fileDiff <= 1 && rankDiff <= 1;
        };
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
