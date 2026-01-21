package be.kdg.ipj3.chess.backend.domain.match.board;

import java.util.ArrayList;
import java.util.List;

public class ChessGeometry {

    public static boolean isDiagonal(Move move) {
        int dCol = Math.abs((move.from().index() / 8) - (move.to().index() / 8));
        int dRow = Math.abs((move.from().index() % 8) - (move.to().index() % 8));
        return dCol == dRow && dCol != 0;
    }

    public static boolean isStraight(Move move) {
        int dCol = Math.abs((move.from().index() / 8) - (move.to().index() / 8));
        int dRow = Math.abs((move.from().index() % 8) - (move.to().index() % 8));
        return (dCol == 0 && dRow != 0) || (dRow == 0 && dCol != 0);
    }

    /**
     * Returns squares strictly BETWEEN from and to.
     * Excludes start and end.
     */
    public static List<Square> getPathBetween(Square from, Square to) {
        List<Square> path = new ArrayList<>();

        int x0 = from.index() / 8;
        int y0 = from.index() % 8;
        int x1 = to.index() / 8;
        int y1 = to.index() % 8;

        int dx = Integer.compare(x1, x0);
        int dy = Integer.compare(y1, y0);

        int curX = x0 + dx;
        int curY = y0 + dy;

        while (curX != x1 || curY != y1) {
            path.add(Square.fromIndex(curY + curX * 8));
            curX += dx;
            curY += dy;
        }

        return path;
    }

}
