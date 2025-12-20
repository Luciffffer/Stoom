package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;

import java.security.SecureRandom;
import java.util.Random;

public class ZobristCalculator {

    // 12 Piece types (6 White + 6 Black) * 64 Squares
    private static final long[][] PIECE_KEYS = new long[12][64];

    // Castling Rights (4 bits: WK, WQ, BK, BQ)
    private static final long[] CASTLING_KEYS = new long[16];

    // En Passant file (0-7 for files a-h, plus one for "none")
    private static final long[] EP_KEYS = new long[9];

    // Side to move (Black to move)
    private static final long BLACK_TO_MOVE_KEY;

    static {
        // Fixed seed for reproducibility
        Random random = new Random(0x12456789ABCDEFL);

        // 1. Fill Piece Keys
        for (int piece = 0; piece < 12; piece++) {
            for (int square = 0; square < 64; square++) {
                PIECE_KEYS[piece][square] = random.nextLong();
            }
        }

        // 2. Fill Castling Keys
        for (int i = 0; i < CASTLING_KEYS.length; i++) {
            CASTLING_KEYS[i] = random.nextLong();
        }

        // 3. Fill En Passant Keys
        for (int i = 0; i < EP_KEYS.length; i++) {
            EP_KEYS[i] = random.nextLong();
        }

        // 4. Side to Move
        BLACK_TO_MOVE_KEY = random.nextLong();
    }

    public static long calculate(Board board) {
        long hash = 0;

        // 1. Pieces
        for (int square = 0; square < 64; square++) {
            var piece = board.getPieceAt(Square.fromIndex(square));
            if (piece.isPresent()) {
                int pieceIndex = getPieceIndex(piece.get());
                hash ^= PIECE_KEYS[pieceIndex][square];
            }
        }

        // 2. Castling Rights
        // encode castling rights into an integer 0-15
        int castlingRights = getCastlingRightsIndex(board);
        hash ^= CASTLING_KEYS[castlingRights];

        // 3. En Passant
        Square epFile = board.getEnPassantTarget();
        if (epFile != null) {
            hash ^= EP_KEYS[epFile.getFile()];
        }

        // 4. Side to Move
        if (board.getToMove() == Color.BLACK) {
            hash ^= BLACK_TO_MOVE_KEY;
        }

        return hash;
    }

    // Helpers

    private static int getPieceIndex(Piece piece) {
        // 0=WP, 1=WN, 2=WB, 3=WR, 4=WQ, 5=WK
        // 6=BP, 7=BN, 8=BB, 9=BR, 10=BQ, 11=BK
        int base = piece.color() == Color.WHITE ? 0 : 6;
        int typeOffset = switch (piece.type()) {
            case PAWN -> 0;
            case KNIGHT -> 1;
            case BISHOP -> 2;
            case ROOK -> 3;
            case QUEEN -> 4;
            case KING -> 5;
        };
        return base + typeOffset;
    }

    private static int getCastlingRightsIndex(Board board) {
        int index = 0;
        if (board.getCastlingRights().canWhiteCastleKingSide()) index |= 1;
        if (board.getCastlingRights().canWhiteCastleQueenSide()) index |= 2;
        if (board.getCastlingRights().canBlackCastleKingSide()) index |= 4;
        if (board.getCastlingRights().canBlackCastleQueenSide()) index |= 8;
        return index;
    }

}
