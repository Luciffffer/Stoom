package be.kdg.ipj3.platform.backend.user.cosmetic.application;


import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;

import java.util.UUID;

public record CosmeticDto(
        UUID id,
        String name,
        String description,
        String imageUrl,
        String previewImageUrl,
        int tokenPrice,
        CosmeticType cosmeticType,
        boolean owned,
        boolean active
) {

    public static CosmeticDto fromDomain(Cosmetic cosmetic, boolean owned, boolean active) {
        return new CosmeticDto(
                cosmetic.getCosmeticId().id(),
                cosmetic.getName(),
                cosmetic.getDescription(),
                cosmetic.getImageUrl(),
                cosmetic.getPreviewImageUrl(),
                cosmetic.getTokenPrice(),
                cosmetic.getCosmeticType(),
                owned,
                active
        );
    }
}
