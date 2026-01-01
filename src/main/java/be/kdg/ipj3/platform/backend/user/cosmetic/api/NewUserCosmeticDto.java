package be.kdg.ipj3.platform.backend.user.cosmetic.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record NewUserCosmeticDto(
        @NotNull
        UUID cosmeticId
) {
}
