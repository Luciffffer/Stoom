package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record LobbyId(UUID id) {
    public LobbyId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static LobbyId fromString(String userId) {
        return new LobbyId(UUID.fromString(userId));
    }

    public static LobbyId create() {
        return new LobbyId(UUID.randomUUID());
    }
}