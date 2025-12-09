package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

public record AchievementDto(
        String id,
        String name,
        String description,
        String iconUrl
) { }