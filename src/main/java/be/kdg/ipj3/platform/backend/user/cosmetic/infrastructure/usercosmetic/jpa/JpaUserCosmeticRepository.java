package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.usercosmetic.jpa;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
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
}