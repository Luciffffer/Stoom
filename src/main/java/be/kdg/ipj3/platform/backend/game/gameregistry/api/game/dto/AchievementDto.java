package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import jakarta.validation.constraints.NotBlank;

public record AchievementDto(
        @NotBlank(message = "Achievement id must not be blank")
        String id,

        @NotBlank(message = "Achievement name must not be blank")
        String name,

        @NotBlank(message = "Achievement description must not be blank")
        String description,

        @NotBlank(message = "Achievement icon URL must not be blank")
        String iconUrl
) {
    public static AchievementDto fromDomain(Achievement achievement, PublicFileManager publicFileManager) {
        return new AchievementDto(
                achievement.id().value(),
                achievement.name(),
                achievement.description(),
                publicFileManager.getPublicUrl(achievement.iconPath())
        );
    }
}
