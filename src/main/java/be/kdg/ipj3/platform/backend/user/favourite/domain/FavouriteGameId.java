package be.kdg.ipj3.platform.backend.user.favourite.domain;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record FavouriteGameId(UUID id) {
    public FavouriteGameId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static FavouriteGameId fromString(String userId) {
        return new FavouriteGameId(UUID.fromString(userId));
    }

    public static FavouriteGameId create() {
        return new FavouriteGameId(UUID.randomUUID());
    }
}
