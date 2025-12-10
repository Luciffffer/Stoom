package be.kdg.ipj3.chess.backend.domain.match.board;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Move(
        Square from,
        Square to,
        Piece.PieceType promotionType
) {
    public Move(Square from, Square to) {
        this(from, to, null);
    }

    public Move {
        // Validate promotionType
        if (promotionType != null) {
            if (promotionType == Piece.PieceType.KING || promotionType == Piece.PieceType.PAWN) {
                throw new IllegalArgumentException("Invalid promotion piece type: " + promotionType);
            }
        }
    }

    public boolean isPromotion() {
        return promotionType != null;
    }
}
