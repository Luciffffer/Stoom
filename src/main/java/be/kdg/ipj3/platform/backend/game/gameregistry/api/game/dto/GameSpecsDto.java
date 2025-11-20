package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GameSpecsDto(
        @NotBlank(message = "Game ID must not be blank")
        String gameId,

        @NotBlank(message = "Title must not be blank")
        String title,

        @NotBlank(message = "Description must not be blank")
        String description,

        @NotNull(message = "Version must not be blank")
        Double version
) {
}
