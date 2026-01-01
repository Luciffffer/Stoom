package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Transactional
@Service
public class UserCosmeticService {

    private final UserCosmeticRepository userCosmeticRepository;
    private final CosmeticRepository cosmeticRepository;

    public UserCosmeticService(UserCosmeticRepository userCosmeticRepository, CosmeticRepository cosmeticRepository) {
        this.userCosmeticRepository = userCosmeticRepository;
        this.cosmeticRepository = cosmeticRepository;
    }

    public List<UserCosmetic> getUserCosmetics(UserId userId) {
        return userCosmeticRepository.findAllByUser(userId);
    }

    public List<UserCosmetic> getUserCosmeticsByType(UserId userId, CosmeticType type) {
        return userCosmeticRepository.findAllByUserAndType(userId, type);
    }

    public List<UserCosmetic> getUserCosmeticByCosmeticId(UserId userId, CosmeticId cosmeticId) {
        return userCosmeticRepository.findByUserAndCosmeticId(userId, cosmeticId);
    }


    public UserCosmetic purchaseCosmetic(UserId userId, CosmeticId cosmeticId) {
        // Check if user already owns the cosmetic
        List<UserCosmetic> existingCosmetics = getUserCosmeticByCosmeticId(userId, cosmeticId);
        if (!existingCosmetics.isEmpty()) {
            throw new RuntimeException("User already owns this cosmetic.");
        }

        // Find cosmetic
        Cosmetic cosmetic = cosmeticRepository.findById(cosmeticId).orElseThrow(cosmeticId::notFound);


        UserCosmetic userCosmetic = UserCosmetic.Create(cosmeticId, userId, cosmetic.getTokenPrice());
        userCosmeticRepository.save(userCosmetic);
        return userCosmetic;
    }

}