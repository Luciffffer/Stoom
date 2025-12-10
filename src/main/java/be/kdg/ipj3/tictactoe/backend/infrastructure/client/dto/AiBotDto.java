package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

public record AiBotDto(
        String id,
        String difficultyLevel,
        String iconUrl,
        int order
) { }