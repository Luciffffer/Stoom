package be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic;

import java.util.List;

public interface CosmeticRepository {
    void save(Cosmetic cosmetic);
    List<Cosmetic> findAll();
    List<Cosmetic> findAllByCosmeticType(CosmeticType cosmeticType);
}