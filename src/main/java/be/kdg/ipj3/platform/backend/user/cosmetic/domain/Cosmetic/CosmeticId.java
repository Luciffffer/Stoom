package be.kdg.ipj3.platform.backend.user.cosmetic.domain.Cosmetic;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record CosmeticId(UUID id) {
    public CosmeticId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Cosmetic with id " + id + " not found");
    }

    public static CosmeticId fromString(String userId) {
        return new CosmeticId(UUID.fromString(userId));
    }

    public static CosmeticId create() {
        return new CosmeticId(UUID.randomUUID());
    }
}
