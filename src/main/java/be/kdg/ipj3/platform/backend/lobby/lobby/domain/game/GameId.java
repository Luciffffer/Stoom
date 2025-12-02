package be.kdg.ipj3.platform.backend.lobby.lobby.domain.game;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

@ValueObject
public record GameId(String id) {
    public GameId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Game with id " + id + " not found");
    }

    public static GameId fromString(String userId) {
        return new GameId(userId);
    }
}