package be.kdg.ipj3.platform.backend.communication.common.domain;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record UserId(UUID id) {
    public UserId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static UserId fromString(String userId) {
        return new UserId(UUID.fromString(userId));
    }

    public static UserId create() {
        return new UserId(UUID.randomUUID());
    }
}
