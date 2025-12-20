package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PlayerProjectionId(UUID id) {
    public PlayerProjectionId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Player projection with id " + id + " not found");
    }

    public static PlayerProjectionId fromString(String userId) {
        return new PlayerProjectionId(UUID.fromString(userId));
    }

    public static PlayerProjectionId create() {
        return new PlayerProjectionId(UUID.randomUUID());
    }
}
