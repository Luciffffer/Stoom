package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record GameSpecsDto(
        @NotBlank(message = "Title must not be blank")
        String title,

        @NotBlank(message = "Description must not be blank")
        String description,

        @NotBlank(message = "Publisher must not be blank")
        String publisher,

        @NotBlank(message = "Category must not be blank")
        String category
) {
    public static GameSpecsDto fromDomain(GameInformation gameInformation) {
        return new GameSpecsDto(
                gameInformation.title(),
                gameInformation.description(),
                gameInformation.publisher(),
                ""
        );
    }
}
