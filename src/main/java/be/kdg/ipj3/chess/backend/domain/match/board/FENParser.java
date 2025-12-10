package be.kdg.ipj3.chess.backend.domain.match.board;

public class FENParser {

    public static Board parse(String fen) {
        if (fen == null || fen.isBlank()) {
            throw new IllegalArgumentException("FEN string cannot be null or blank");
        }

        String[] parts = fen.split(" ");
        if (parts.length != 6) {
            throw new IllegalArgumentException("Invalid FEN: Must have 6 parts. Found " + parts.length);
        }

        // Piece placement
        Piece[] squares = parsePiecePlacement(parts[0]);

        // Active color
        Color toMove = parseColor(parts[1]);

        // Castling rights
        CastlingRights castlingRights = parseCastlingRights(parts[2]);

        // En passant target square
        Square enPassantTarget = parseEnPassant(parts[3]);

        // Half-move clock
        int halfMoveClock = Integer.parseInt(parts[4]);

        // Full-move number
        int fullMoveNumber = Integer.parseInt(parts[5]);

        return new Board(squares, toMove, castlingRights, enPassantTarget, halfMoveClock, fullMoveNumber);
    }

    private static Piece[] parsePiecePlacement(String placement) {
        // 0 = a1, 1 = a2, ..., 7 = a8, 8 = b1, 9 = b2, ..., 63 = h8
        Piece[] squares = new Piece[64];
        String[] ranks = placement.split("/");

        if (ranks.length != 8) {
            throw new IllegalArgumentException("Invalid FEN: Must have 8 ranks. Found " + ranks.length);
        }

        // FEN starts at rank 8 down to rank 1
        for (int r = 0; r < 8; r++) {
            String rankStr = ranks[r];
            int rankIndex = 7 - r; // Convert to 0-based index (0 = rank 1, 7 = rank 8)
            int fileIndex = 0; // 0 = a-file, 7 = h-file

            for (char c : rankStr.toCharArray()) {
                if (Character.isDigit(c)) {
                    // Digits represent empty squares
                    int emptySquares = Character.getNumericValue(c);
                    fileIndex += emptySquares;
                } else {
                    if (fileIndex > 7) throw new IllegalArgumentException(
                            "Invalid FEN: Too many pieces in rank " + (rankIndex + 1));

                    int squareIndex = fileIndex * 8 + rankIndex;
                    squares[squareIndex] = charToPiece(c);
                    fileIndex++;
                }
            }
        }
        return squares;
    }

    private static Color parseColor(String s) {
        return s.equals("w") ? Color.WHITE : Color.BLACK;
    }

    private static CastlingRights parseCastlingRights(String s) {
        if (s.equals("-")) return CastlingRights.none();

        boolean whiteKing = s.contains("K");
        boolean whiteQueen = s.contains("Q");
        boolean blackKing = s.contains("k");
        boolean blackQueen = s.contains("q");

        return new CastlingRights(whiteKing, whiteQueen, blackKing, blackQueen);
    }

    private static Square parseEnPassant(String s) {
        if (s.equals("-")) return null;
        return Square.fromString(s);
    }

    private static Piece charToPiece(char c) {
        Color color = Character.isUpperCase(c) ? Color.WHITE : Color.BLACK;
        Piece.PieceType type = switch (Character.toLowerCase(c)) {
            case 'p' -> Piece.PieceType.PAWN;
            case 'n' -> Piece.PieceType.KNIGHT;
            case 'b' -> Piece.PieceType.BISHOP;
            case 'r' -> Piece.PieceType.ROOK;
            case 'q' -> Piece.PieceType.QUEEN;
            case 'k' -> Piece.PieceType.KING;
            default -> throw new IllegalArgumentException("Unknown piece char: " + c);
        };
        return new Piece(color, type);
    }

}
