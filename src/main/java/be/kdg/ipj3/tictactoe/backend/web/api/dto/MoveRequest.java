package be.kdg.ipj3.tictactoe.backend.web.api.dto;

public record MoveRequest(
        String sessionId,
        int row,
        int col
){ }
