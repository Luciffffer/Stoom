package be.kdg.ipj3.platform.backend.user.favourite.domain;

import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@AggregateRoot
public record FavouriteGame(FavouriteGameId id, GameId gameId, UserId userId, LocalDateTime markedAt) {
    public FavouriteGame {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(gameId, "gameId must not be null");
        Assert.notNull(userId, "userId must not be null");
        Assert.notNull(markedAt, "markedAt must not be null");

    }

    public static FavouriteGame create(FavouriteGameId id, GameId gameId, UserId userId) {
        return new FavouriteGame(id, gameId, userId, LocalDateTime.now());
    }
}
