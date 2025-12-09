package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import jakarta.validation.constraints.NotBlank;

public record AiBotDto(
        @NotBlank(message = "Id must not be blank")
        String id,

        @NotBlank(message = "Name must not be blank")
        String difficultyLevel,

        @NotBlank(message = "Icon URL must not be blank")
        String iconUrl,

        int order
) {
}
