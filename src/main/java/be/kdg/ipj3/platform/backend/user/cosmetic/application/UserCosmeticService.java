package be.kdg.ipj3.platform.backend.user.cosmetic.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class UserCosmeticService {

    private final UserCosmeticRepository userCosmeticRepository;
    private final CosmeticRepository cosmeticRepository;
    private final UserRepository userRepository;

    public UserCosmeticService(UserCosmeticRepository userCosmeticRepository, CosmeticRepository cosmeticRepository, UserRepository userRepository) {
        this.userCosmeticRepository = userCosmeticRepository;
        this.cosmeticRepository = cosmeticRepository;
        this.userRepository = userRepository;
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

        // Check if user has enough tokens
        User user = userRepository.findById(userId).orElseThrow(userId::notFound);
        if (user.getTokenBalance() < cosmetic.getTokenPrice()) {
            throw new RuntimeException("User does not have enough tokens to purchase this cosmetic.");
        }

        // Deduct tokens from user
        user.deductTokens(cosmetic.getTokenPrice());
        userRepository.save(user);

        UserCosmetic userCosmetic = UserCosmetic.Create(cosmeticId, userId, cosmetic.getTokenPrice());
        userCosmeticRepository.save(userCosmetic);
        return userCosmetic;
    }

    public UserCosmetic updateCosmeticActiveState(UserId userId, CosmeticId cosmeticId, boolean active) {
        UserCosmetic userCosmetic = userCosmeticRepository
                .findByUserAndCosmeticId(userId, cosmeticId)
                .stream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException("User does not own this cosmetic."));


        if (active && !userCosmetic.isActive()) {
            Cosmetic cosmetic = cosmeticRepository.findById(cosmeticId)
                    .orElseThrow(cosmeticId::notFound);

            userCosmeticRepository.deactivateAllByUserAndType(
                    userId, cosmetic.getCosmeticType()
            );
        }

        userCosmetic.updateActive(active);
        userCosmeticRepository.save(userCosmetic);
        return userCosmetic;
    }

    public Optional<Cosmetic> getActiveUserCosmeticOfType(UserId userId, CosmeticType type) {
        return userCosmeticRepository.findActiveByUserAndType(userId, type)
                .flatMap(userCosmetic -> cosmeticRepository.findById(userCosmetic.getCosmeticId()));
    }





}