package be.kdg.ipj3.platform.backend.user.api;

import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;

import java.util.Optional;

public interface UserCosmeticApi {
    Optional<CosmeticDto> getActiveUserCosmeticOfType(UserId userId, CosmeticTypeDto type);
}
