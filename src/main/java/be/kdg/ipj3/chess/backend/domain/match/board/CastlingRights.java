package be.kdg.ipj3.chess.backend.domain.match.board;

public record CastlingRights(
        boolean whiteKingside,
        boolean whiteQueenside,
        boolean blackKingside,
        boolean blackQueenside
) {
    public static CastlingRights none() {
        return new CastlingRights(false, false, false, false);
    }

    public static CastlingRights all() {
        return new CastlingRights(true, true, true, true);
    }

    // Getters

    public boolean isEmpty() {
        return !whiteKingside && !whiteQueenside && !blackKingside && !blackQueenside;
    }

    public boolean canWhiteCastleKingSide() {
        return whiteKingside;
    }

    public boolean canWhiteCastleQueenSide() {
        return whiteQueenside;
    }

    public boolean canBlackCastleKingSide() {
        return blackKingside;
    }

    public boolean canBlackCastleQueenSide() {
        return blackQueenside;
    }
}
