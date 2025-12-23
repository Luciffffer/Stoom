package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import be.kdg.ipj3.platform.backend.game.common.domain.Money;

import java.util.List;
import java.util.Set;

public record GameInformation(
        String title,
        String description,
        String publisher,
        int playerCount,
        ImageAssets imageAssets,
        Set<Category> categories,
        Money price,
        String rulesDocumentId
) {
    public static GameInformation create(
            String title,
            String description,
            String publisher,
            int playerCount,
            ImageAssets imageAssets,
            Set<Category> categories,
            Money price,
            String rulesDocumentId
    ) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title cannot be null or blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be null or blank");
        }
        if (publisher == null || publisher.isBlank()) {
            throw new IllegalArgumentException("Publisher cannot be null or blank");
        }
        if (playerCount < 2) {
            throw new IllegalArgumentException("Player count must be at least 2");
        }
        if (imageAssets == null) {
            throw new IllegalArgumentException("Image assets cannot be null");
        }
        if (categories == null || categories.isEmpty()) {
            throw new IllegalArgumentException("Categories cannot be null or empty");
        }
        if(price == null || price.isNegative()) {
            throw new IllegalArgumentException("Price cannot be null or negative");
        }


        return new GameInformation(
                title,
                description,
                publisher,
                playerCount,
                imageAssets,
                categories,
                price,
                rulesDocumentId
        );
    }

    public record ImageAssets(
            String coverImagePath,
            String bannerImagePath,
            List<String> screenshotPaths
    ) { }
}
