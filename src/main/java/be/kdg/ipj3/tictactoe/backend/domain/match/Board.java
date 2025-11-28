package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class Board {
    private static final Logger log = LoggerFactory.getLogger(Board.class);
    private final BoardId id;
    private String[][] Grid;



    public Board(BoardId id, String[][] grid) {
        this.id = id;
        Grid = grid;
    }

    public Board(BoardId id) {
        this.id = id;
        this.Grid = new String[3][3];
    }

    public String[][] getGrid() {
        return Grid;
    }

    public BoardId getId() {
        return id;
    }

    public boolean isValidMove(int row, int col) {
        if (row < 0 || row >= 3 || col < 0 || col >= 3) return false;
        return Grid[row][col] == null;
    }

    public void makeMove(int row, int col, Symbol symbol) {
        if (!isValidMove(row, col)) {
            throw new IllegalArgumentException("Invalid move at " + row + "," + col);
        }
        Grid[row][col] = symbol.name();
    }

    public boolean isWinner(Symbol symbol) {
        log.info("isWinner() checking for board");
        log.info(Grid.toString());
        String s = symbol.name();
        // rows
        for (int r=0;r<3;r++) {
            if (s.equals(Grid[r][0]) && s.equals(Grid[r][1]) && s.equals(Grid[r][2])) return true;
        }
        // cols
        for (int c=0;c<3;c++) {
            if (s.equals(Grid[0][c]) && s.equals(Grid[1][c]) && s.equals(Grid[2][c])) return true;
        }
        // diagonals
        if (s.equals(Grid[0][0]) && s.equals(Grid[1][1]) && s.equals(Grid[2][2])) return true;
        if (s.equals(Grid[0][2]) && s.equals(Grid[1][1]) && s.equals(Grid[2][0])) return true;

        return false;
    }

    public boolean isDraw() {
        log.info("isDraw() checking for board");
        log.info(Grid.toString());
        for (int r=0;r<3;r++) for (int c=0;c<3;c++) if (Grid[r][c] == null) return false;
        // no null cells -> draw
        return true;
    }

}
