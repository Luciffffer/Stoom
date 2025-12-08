package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBot;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AiBotDto(
        @NotBlank(message = "AI Bot id must not be blank") String id,

        @NotBlank(message = "AI Bot difficulty level must not be blank") String difficultyLevel,

        @NotBlank(message = "AI Bot icon URL must not be blank") String iconUrl,

        @NotNull(message = "AI Bot order must not be null") @Min(value = 0, message = "AI Bot order must be at least 0") Integer order) {
    public static AiBotDto fromDomain(AiBot aiBot, PublicFileManager publicFileManager) {
        return new AiBotDto(
                aiBot.id().value(),
                aiBot.difficultyLevel(),
                publicFileManager.getPublicUrl(aiBot.iconPath()),
                aiBot.order());
    }
}
