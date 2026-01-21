package be.kdg.ipj3.platform.backend.user.cosmetic.domain.usercosmetic;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record UserCosmeticId(UUID id) {
    public UserCosmeticId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("UserCosmetic with id " + id + " not found");
    }

    public static UserCosmeticId fromString(String userId) {
        return new UserCosmeticId(UUID.fromString(userId));
    }

    public static UserCosmeticId create() {
        return new UserCosmeticId(UUID.randomUUID());
    }
}
