package be.kdg.ipj3.platform.backend.user.api;

import be.kdg.ipj3.platform.backend.game.api.GameId;

import java.util.List;

public interface FavouriteGameApi {
    List<GameId> getFavouriteGameIdsForUser(UserId userId);
    boolean isGameFavouriteForUser(UserId userId, GameId gameId);
}
