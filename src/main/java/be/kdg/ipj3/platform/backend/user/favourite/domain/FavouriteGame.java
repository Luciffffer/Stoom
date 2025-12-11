package be.kdg.ipj3.platform.backend.user.favourite.domain;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@AggregateRoot
public class FavouriteGame {
    private final FavouriteGameId id;
    private final GameId gameId;
    private final UserId userId;
    private final LocalDateTime markedAt;

    public FavouriteGame(FavouriteGameId id, GameId gameId, UserId userId, LocalDateTime markedAt) {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(gameId, "gameId must not be null");
        Assert.notNull(userId, "userId must not be null");
        Assert.notNull(markedAt, "markedAt must not be null");

        this.id = id;
        this.gameId = gameId;
        this.userId = userId;
        this.markedAt = markedAt;
    }

    public static FavouriteGame create(FavouriteGameId id,GameId gameId, UserId userId) {
        return new FavouriteGame(id, gameId, userId, LocalDateTime.now());
    }

    public FavouriteGameId getId() {
        return id;
    }

    public LocalDateTime getMarkedAt() {
        return markedAt;
    }

    public UserId getUserId() {
        return userId;
    }

    public GameId getGameId() {
        return gameId;
    }
}
