package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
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

        // Get user's owned cosmetic IDs
        Set<UUID> ownedCosmeticIds = userCosmeticService.getUserCosmetics(userId)
                .stream()
                .map(uc -> uc.getCosmeticId().id())
                .collect(Collectors.toSet());

        // Map to DTOs with ownership flag
        return cosmetics.stream()
                .map(cosmetic -> CosmeticDto.fromDomain(
                        cosmetic,
                        ownedCosmeticIds.contains(cosmetic.getCosmeticId().id())
                ))
                .toList();
    }

}