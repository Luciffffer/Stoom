package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic.jpa;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaUserCosmeticRepository extends JpaRepository<JpaUserCosmeticEntity, UUID> {

    List<JpaUserCosmeticEntity> findAllByUserId(UUID userId);

    @Query("""
        SELECT uc
        FROM JpaUserCosmeticEntity uc
        JOIN JpaCosmeticEntity c ON uc.cosmeticId = c.id
        WHERE uc.userId = :userId AND c.cosmeticType = :cosmeticType
    """)
    List<JpaUserCosmeticEntity> findAllByUserIdAndCosmeticType(UUID userId, Enum cosmeticType);

    List<JpaUserCosmeticEntity> findAllByUserIdAndCosmeticId(UUID userId, UUID cosmeticId);

    @Modifying
    @Query("""
        UPDATE JpaUserCosmeticEntity uc
        SET uc.active = false
        WHERE uc.userId = :userId
        AND uc.cosmeticId IN (
            SELECT c.id FROM JpaCosmeticEntity c WHERE c.cosmeticType = :cosmeticType
        )
    """)
    void deactivateAllByUserIdAndCosmeticType(UUID userId, CosmeticType cosmeticType);

    @Query("""
        SELECT uc
        FROM JpaUserCosmeticEntity uc
        JOIN JpaCosmeticEntity c ON uc.cosmeticId = c.id
        WHERE uc.userId = :userId 
        AND c.cosmeticType = :cosmeticType 
        AND uc.active = :active
    """)
    Optional<JpaUserCosmeticEntity> findByUserIdAndCosmeticTypeAndActive(UUID userId, CosmeticType cosmeticType, boolean active);
}