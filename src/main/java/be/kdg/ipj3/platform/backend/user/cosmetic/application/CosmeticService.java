package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.internalapi.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Transactional
@Service
public class CosmeticService {

    private final CosmeticRepository cosmeticRepository;
    private final UserCosmeticService userCosmeticService;

    public CosmeticService(CosmeticRepository cosmeticRepository, UserCosmeticService userCosmeticService) {
        this.cosmeticRepository = cosmeticRepository;
        this.userCosmeticService = userCosmeticService;
    }

    public List<Cosmetic> getAllCosmetics() {
        return cosmeticRepository.findAll();
    }

    public List<Cosmetic> getCosmeticsByType(CosmeticType cosmeticType) {
        return cosmeticRepository.findAllByCosmeticType(cosmeticType);
    }

    public List<CosmeticDto> getAllCosmeticsWithOwnership(UserId userId, CosmeticType type) {
        // Get all cosmetics (filtered by type if specified)
        List<Cosmetic> cosmetics = (type == null)
                ? getAllCosmetics()
                : getCosmeticsByType(type);

        // Get user's cosmetics with active flag
        Map<UUID, Boolean> userCosmeticActiveMap = userCosmeticService.getUserCosmetics(userId)
                .stream()
                .collect(Collectors.toMap(
                        uc -> uc.getCosmeticId().id(),
                        UserCosmetic::isActive
                ));

        // Map to DTOs with ownership and active flag
        return cosmetics.stream()
                .map(cosmetic -> {
                    UUID cosmeticId = cosmetic.getCosmeticId().id();
                    boolean owned = userCosmeticActiveMap.containsKey(cosmeticId);
                    boolean active = userCosmeticActiveMap.getOrDefault(cosmeticId, false);

                    return CosmeticDto.fromDomain(cosmetic, owned, active);
                })
                .toList();
    }

}