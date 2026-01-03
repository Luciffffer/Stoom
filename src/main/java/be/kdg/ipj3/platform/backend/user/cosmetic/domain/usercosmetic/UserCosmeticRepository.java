package be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.util.List;
import java.util.Optional;

public interface UserCosmeticRepository {
    void save(UserCosmetic userCosmetic);
    List<UserCosmetic> findAllByUser(UserId userId);
    List<UserCosmetic> findAllByUserAndType(UserId userId, CosmeticType cosmeticType);
    List<UserCosmetic> findByUserAndCosmeticId(UserId userId, CosmeticId cosmeticId);
    void deactivateAllByUserAndType(UserId userId, CosmeticType cosmeticType);
    Optional<UserCosmetic> findActiveByUserAndType(UserId userId, CosmeticType cosmeticType);
}
