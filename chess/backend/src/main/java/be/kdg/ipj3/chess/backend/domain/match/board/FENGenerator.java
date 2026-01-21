package be.kdg.ipj3.chess.backend.domain.match.board;

public class FENGenerator {

    public static String generate(Board board) {
        return generate(board, false);
    }

    public static String generate(Board board, boolean excludeEnPassant) {
        StringBuilder sb = new StringBuilder();

        // Piece Placement
        sb.append(generatePiecePlacement(board));
        sb.append(" ");

        // Active Color
        sb.append(board.getToMove() == Color.WHITE ? "w" : "b");
        sb.append(" ");

        // Castling Rights
        sb.append(generateCastlingRights(board.getCastlingRights()));
        sb.append(" ");

        // En Passant Target
        if (excludeEnPassant) {
            sb.append("- ");
        } else {
            Square ep = board.getEnPassantTarget();
            sb.append(ep == null ? "-" : ep.toString().toLowerCase());
            sb.append(" ");
        }

        // Clocks
        sb.append(board.getHalfMoveClock());
        sb.append(" ");
        sb.append(board.getFullMoveNumber());

        return sb.toString();
    }

    private static String generatePiecePlacement(Board board) {
        StringBuilder sb = new StringBuilder();

        // Iterate from Rank 8 down to Rank 1
        for (int rank = 7; rank >= 0; rank--) {
            int emptyCount = 0;

            for (int file = 0; file < 8; file++) {
                int squareIndex = (file * 8) + rank;
                Square square = Square.fromIndex(squareIndex);
                var pieceOpt = board.getPieceAt(square);

                if (pieceOpt.isEmpty()) {
                    emptyCount++;
                } else {
                    if (emptyCount > 0) {
                        sb.append(emptyCount);
                        emptyCount = 0;
                    }
                    sb.append(pieceToChar(pieceOpt.get()));
                }
            }

            // End of rank: append remaining empty count
            if (emptyCount > 0) {
                sb.append(emptyCount);
            }

            // Append slash separator unless it's the last rank
            if (rank > 0) {
                sb.append("/");
            }
        }
        return sb.toString();
    }

    private static String generateCastlingRights(CastlingRights rights) {
        if (rights.isEmpty()) return "-";

        StringBuilder sb = new StringBuilder();
        if (rights.canWhiteCastleKingSide()) sb.append("K");
        if (rights.canWhiteCastleQueenSide()) sb.append("Q");
        if (rights.canBlackCastleKingSide()) sb.append("k");
        if (rights.canBlackCastleQueenSide()) sb.append("q");

        return sb.toString();
    }

    private static char pieceToChar(Piece piece) {
        char c = switch (piece.type()) {
            case PAWN -> 'p';
            case KNIGHT -> 'n';
            case BISHOP -> 'b';
            case ROOK -> 'r';
            case QUEEN -> 'q';
            case KING -> 'k';
        };
        return piece.isWhite() ? Character.toUpperCase(c) : c;
    }

}
