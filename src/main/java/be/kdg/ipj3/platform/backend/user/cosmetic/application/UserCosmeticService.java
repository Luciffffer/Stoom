package be.kdg.ipj3.platform.backend.user.cosmetic.application;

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

    public UserCosmeticService(UserCosmeticRepository userCosmeticRepository) {
        this.userCosmeticRepository = userCosmeticRepository;
    }

    public List<UserCosmetic> getUserCosmetics(UserId userId) {
        return userCosmeticRepository.findAllByUser(userId);
    }

    public List<UserCosmetic> getUserCosmeticsByType(UserId userId, CosmeticType type) {
        return userCosmeticRepository.findAllByUserAndType(userId, type);
    }

}