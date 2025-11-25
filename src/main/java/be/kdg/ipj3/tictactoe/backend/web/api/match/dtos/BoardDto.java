package be.kdg.ipj3.tictactoe.backend.web.api.match.dtos;

import be.kdg.ipj3.tictactoe.backend.domain.match.Board;

import java.util.UUID;


public record BoardDto(
        UUID id,
        String[][] grid
        ) {

    public static BoardDto from(final Board board) {
        return new BoardDto(
                board.getId().id(),
                board.getGrid()
        );
    }
}