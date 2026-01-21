package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record PlayerId(UUID id) {
    public PlayerId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Player with id " + id + " not found");
    }

    public static PlayerId fromString(String userId) {
        return new PlayerId(UUID.fromString(userId));
    }

    public static PlayerId create() {
        return new PlayerId(UUID.randomUUID());
    }
}
