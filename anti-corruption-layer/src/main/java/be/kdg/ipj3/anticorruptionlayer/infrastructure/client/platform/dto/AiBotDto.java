package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

public record AiBotDto(
        String id,
        String difficultyLevel,
        String iconUrl,
        int order
) {
}
