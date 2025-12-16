package be.kdg.ipj3.chess.backend.infrastructure.client.mappers;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;

public class String2DArrayBoardMapper {

    public static String[][] mapToString2DArray(Board board) {
        var squares = board.getSquares();
        String[][] boardArray = new String[8][8];

        for (int i = 0; i < 64; i++) {
            int file = i / 8; // 0 to 7 for files a to h
            int rank = i % 8; // 0 to 7 for ranks 1 to 8

            // Convert to 2d array indices (rank 8 at index 0, rank 1 at index 7)
            int row = 7 - rank; // Invert rank for array indexing
            int col = file;

            var square = squares[i];
            boardArray[row][col] = square == null ? null : String.valueOf(square.getFenSymbol());
        }

        return boardArray;
    }

    public static Piece[] mapToPieceArray(String[][] board) {
        var squares = new Piece[64];

        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                int file = col; // 0 to 7 for files a to h
                int rank = 7 - row; // Invert row for rank 1 to 8

                int index = file * 8 + rank;

                String symbol = board[row][col];
                squares[index] = Piece.fromFenSymbol(symbol.charAt(0));
            }
        }

        return squares;
    }

    public static Move coordinatesToMove(int[][] coordinates) {
        int fromRow = coordinates[0][0];
        int fromCol = coordinates[0][1];
        int toRow = coordinates[1][0];
        int toCol = coordinates[1][1];

        int fromIndex = coordinateToIndex(fromRow, fromCol);
        int toIndex = coordinateToIndex(toRow, toCol);

        return new Move(
                Square.fromIndex(fromIndex),
                Square.fromIndex(toIndex)
        );
    }

    private static int coordinateToIndex(int row, int col) {
        int file = col;  // 0-7 for files a-h
        int rank = 7 - row;  // Invert row to get rank 1-8
        return file * 8 + rank;
    }

}
