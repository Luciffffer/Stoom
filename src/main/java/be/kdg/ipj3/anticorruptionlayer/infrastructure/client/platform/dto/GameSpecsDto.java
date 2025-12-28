package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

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
}
