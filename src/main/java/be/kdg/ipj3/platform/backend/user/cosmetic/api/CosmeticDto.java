package be.kdg.ipj3.platform.backend.user.cosmetic.api;


import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticType;

import java.util.UUID;

public record CosmeticDto(
        UUID id,
        String name,
        String description,
        String imageUrl,
        String previewImageUrl,
        int tokenPrice,
        CosmeticType cosmeticType
) {

    public static CosmeticDto fromDomain(Cosmetic cosmetic) {
        return new CosmeticDto(
                cosmetic.getCosmeticId().id(),
                cosmetic.getName(),
                cosmetic.getDescription(),
                cosmetic.getImageUrl(),
                cosmetic.getPreviewImageUrl(),
                cosmetic.getTokenPrice(),
                cosmetic.getCosmeticType()
        );
    }
}
