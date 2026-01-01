package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic;


import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticId;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa.JpaCosmeticEntity;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.cosmetic.jpa.JpaCosmeticRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbCosmeticRepository implements CosmeticRepository {

    private final JpaCosmeticRepository jpaCosmeticRepository;

    public DbCosmeticRepository(JpaCosmeticRepository jpaCosmeticRepository) {
        this.jpaCosmeticRepository = jpaCosmeticRepository;
    }

    @Override
    public void save(Cosmetic cosmetic) {
        jpaCosmeticRepository.save(JpaCosmeticEntity.fromDomain(cosmetic));
    }

    @Override
    public List<Cosmetic> findAll() {
        return jpaCosmeticRepository.findAll()
                .stream()
                .map(JpaCosmeticEntity::toDomain)
                .toList();
    }

    @Override
    public List<Cosmetic> findAllByCosmeticType(CosmeticType cosmeticType) {
        return jpaCosmeticRepository.findAllByCosmeticType(cosmeticType)
                .stream()
                .map(JpaCosmeticEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Cosmetic> findById(CosmeticId id) {
        return jpaCosmeticRepository.findById(id.id()).map(JpaCosmeticEntity::toDomain);
    }
}

