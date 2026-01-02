package be.kdg.ipj3.platform.backend.user.internalapi;

import java.util.Optional;

public interface UserCosmeticApi {
    Optional<CosmeticDto> getActiveUserCosmeticOfType(UserId userId, CosmeticTypeDto type);
}
