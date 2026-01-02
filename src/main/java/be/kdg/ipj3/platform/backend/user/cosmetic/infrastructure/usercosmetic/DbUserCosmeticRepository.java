package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic.UserCosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic.jpa.JpaUserCosmeticEntity;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic.jpa.JpaUserCosmeticRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Repository
public class DbUserCosmeticRepository implements UserCosmeticRepository {

    private final JpaUserCosmeticRepository jpaUserCosmeticRepository;

    public DbUserCosmeticRepository(JpaUserCosmeticRepository jpaUserCosmeticRepository) {
        this.jpaUserCosmeticRepository = jpaUserCosmeticRepository;
    }

    @Override
    public void save(UserCosmetic userCosmetic) {
        jpaUserCosmeticRepository.save(JpaUserCosmeticEntity.fromDomain(userCosmetic));
    }

    @Override
    public List<UserCosmetic> findAllByUser(UserId userId) {
        return jpaUserCosmeticRepository.findAllByUserId(userId.id())
                .stream()
                .map(JpaUserCosmeticEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserCosmetic> findAllByUserAndType(UserId userId, CosmeticType cosmeticType) {
        return jpaUserCosmeticRepository.findAllByUserIdAndCosmeticType(userId.id(), cosmeticType)
                .stream()
                .map(JpaUserCosmeticEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<UserCosmetic> findByUserAndCosmeticId(UserId userId, CosmeticId cosmeticId) {
        return jpaUserCosmeticRepository.findAllByUserIdAndCosmeticId(userId.id(), cosmeticId.id())
                .stream()
                .map(JpaUserCosmeticEntity::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deactivateAllByUserAndType(UserId userId, CosmeticType cosmeticType) {
        jpaUserCosmeticRepository.deactivateAllByUserIdAndCosmeticType(userId.id(), cosmeticType);
    }

    @Override
    public Optional<UserCosmetic> findActiveByUserAndType(UserId userId, CosmeticType cosmeticType) {
        return jpaUserCosmeticRepository.findByUserIdAndCosmeticTypeAndActive(userId.id(), cosmeticType, true)
                .map(JpaUserCosmeticEntity::toDomain);
    }
}
