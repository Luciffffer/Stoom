package be.kdg.ipj3.tictactoe.backend.domain.match;

import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

import java.util.List;

public class Board {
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
}
