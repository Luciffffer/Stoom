package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.game.GameSpecs;

import java.math.BigDecimal;
import java.util.List;

public record GameSpecsDto(
        String title,
        String description,
        String publisher,
        List<String> categories,
        int playerCount,
        String coverImageUrl,
        String bannerImageUrl,
        List<String> screenshotUrls,
        BigDecimal price
) {
    public static GameSpecsDto fromDomain(GameSpecs specs) {
        return new GameSpecsDto(
                specs.title(),
                specs.description(),
                specs.publisher(),
                specs.categories(),
                specs.playerCount(),
                specs.coverImageUrl(),
                specs.bannerImageUrl(),
                specs.screenshotUrls(),
                specs.price()
        );
    }
}
