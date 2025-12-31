package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.jpa;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaCosmeticRepository extends JpaRepository<JpaCosmeticEntity, UUID> {
    List<JpaCosmeticEntity> findAllByCosmeticType(CosmeticType cosmeticType);
}
