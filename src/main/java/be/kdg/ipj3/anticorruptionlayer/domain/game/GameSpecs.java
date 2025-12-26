package be.kdg.ipj3.anticorruptionlayer.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;

import java.math.BigDecimal;
import java.util.List;

@ValueObject
public record GameSpecs(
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
