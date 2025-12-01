package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.List;

public record GameSpecsDto(
        @NotBlank(message = "Title must not be blank")
        String title,

        @NotBlank(message = "Description must not be blank")
        String description,

        @NotBlank(message = "Publisher must not be blank")
        String publisher,

        @NotNull(message = "Categories must not be null")
        List<String> categories,

        @NotNull(message = "Player count must not be null")
        @Min(value = 2, message = "Player count must be at least 2")
        int playerCount,

        @NotBlank(message = "Cover image URLs must not be blank")
        String coverImageUrl,

        @NotBlank(message = "Banner image URLs must not be blank")
        String bannerImageUrl,

        @NotNull(message = "Screenshot URLs must not be null")
        List<String> screenshotUrls,

        @NotNull(message = "Price must not be null")
        BigDecimal price

) {
    public static GameSpecsDto fromDomain(
            GameInformation gameInformation,
            PublicFileManager publicFileManager
    ) {
        String coverImageUrl = publicFileManager.getPublicUrl(gameInformation.imageAssets().coverImagePath());
        String bannerImageUrl = publicFileManager.getPublicUrl(gameInformation.imageAssets().bannerImagePath());
        List<String> screenshotUrls = gameInformation.imageAssets().screenshotPaths().stream()
                .map(publicFileManager::getPublicUrl)
                .toList();

        return new GameSpecsDto(
                gameInformation.title(),
                gameInformation.description(),
                gameInformation.publisher(),
                gameInformation.categories().stream().map(Category::name).toList(),
                gameInformation.playerCount(),
                coverImageUrl,
                bannerImageUrl,
                screenshotUrls,
                gameInformation.price().amount()
        );
    }
}
