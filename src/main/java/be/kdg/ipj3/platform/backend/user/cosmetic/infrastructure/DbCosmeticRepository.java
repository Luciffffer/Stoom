package be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure;

import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticRepository;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.jpa.JpaCosmeticEntity;
import be.kdg.ipj3.platform.backend.user.cosmetic.infrastructure.jpa.JpaCosmeticRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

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
}

