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

    public CastlingRights removeWhite() {
        return new CastlingRights(false, false, blackKingside, blackQueenside);
    }

    public CastlingRights removeBlack() {
        return new CastlingRights(whiteKingside, whiteQueenside, false, false);
    }

    public CastlingRights removeWhiteKingSide() {
        return new CastlingRights(false, whiteQueenside, blackKingside, blackQueenside);
    }

    public CastlingRights removeWhiteQueenSide() {
        return new CastlingRights(whiteKingside, false, blackKingside, blackQueenside);
    }

    public CastlingRights removeBlackKingSide() {
        return new CastlingRights(whiteKingside, whiteQueenside, false, blackQueenside);
    }

    public CastlingRights removeBlackQueenSide() {
        return new CastlingRights(whiteKingside, whiteQueenside, blackKingside, false);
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
