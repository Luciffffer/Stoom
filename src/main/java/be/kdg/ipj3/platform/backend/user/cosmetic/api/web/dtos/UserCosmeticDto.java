package be.kdg.ipj3.platform.backend.user.cosmetic.api.web.dtos;


import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;

import java.time.LocalDateTime;

public record UserCosmeticDto(
        UserCosmeticId id,
        CosmeticId cosmeticId,
        LocalDateTime purchasedAt,
        int tokensPaid,
        boolean active
) {
    public static UserCosmeticDto fromDomain(UserCosmetic userCosmetic) {
        return new UserCosmeticDto(
                userCosmetic.getId(),
                userCosmetic.getCosmeticId(),
                userCosmetic.getPurchasedAt(),
                userCosmetic.getTokensPaid(),
                userCosmetic.isActive()
        );
    }
}

