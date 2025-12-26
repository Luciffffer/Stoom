package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.game.AiBot;

public record AiBotDto(
        String id,
        String difficultyLevel,
        String iconUrl,
        int order
) {
    public static AiBotDto fromDomain(AiBot aiBot) {
        return new AiBotDto(
                aiBot.id(),
                aiBot.difficultyLevel(),
                aiBot.iconUrl(),
                aiBot.order()
        );
    }
}
