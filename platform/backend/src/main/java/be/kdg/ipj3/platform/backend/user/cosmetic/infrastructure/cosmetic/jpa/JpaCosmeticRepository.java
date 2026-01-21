package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaCosmeticRepository extends JpaRepository<be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa.JpaCosmeticEntity, UUID> {
    List<be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa.JpaCosmeticEntity> findAllByCosmeticType(CosmeticType cosmeticType);
}
