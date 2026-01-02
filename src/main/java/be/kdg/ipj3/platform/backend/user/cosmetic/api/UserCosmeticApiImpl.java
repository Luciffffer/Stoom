package be.kdg.ipj3.platform.backend.user.cosmetic.api;

import be.kdg.ipj3.platform.backend.user.cosmetic.application.UserCosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class UserCosmeticApiImpl implements UserCosmeticApi {

    private final UserCosmeticService userCosmeticService;

    public UserCosmeticApiImpl(UserCosmeticService userCosmeticService) {
        this.userCosmeticService = userCosmeticService;
    }

    @Override
    public Optional<CosmeticDto> getActiveUserCosmeticOfType(UserId userId, CosmeticTypeDto type) {
        return userCosmeticService.getActiveUserCosmeticOfType(userId, mapCosmeticTypeDto(type))
                .map(cosmetic -> CosmeticDto.fromDomain(cosmetic, true, true));
    }

    private CosmeticType mapCosmeticTypeDto(CosmeticTypeDto dto) {
        return CosmeticType.valueOf(dto.name());
    }
}
