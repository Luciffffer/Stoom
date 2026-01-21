package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBot;

public record AiBotDto(
        String id,
        String difficultyLevel,
        String iconUrl,
        int order
) {
    public static AiBotDto fromDomain(AiBot aiBot, String baseUrl) {
        return new AiBotDto(
                aiBot.id().value(),
                aiBot.difficultyLevel(),
                baseUrl + "/" + aiBot.iconPath(),
                aiBot.order()
        );
    }
}
