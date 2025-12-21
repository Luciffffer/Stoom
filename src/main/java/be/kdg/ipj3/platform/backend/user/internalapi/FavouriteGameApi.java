package be.kdg.ipj3.platform.backend.user.internalapi;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;

import java.util.List;

public interface FavouriteGameApi {
    List<GameId> getFavouriteGameIdsForUser(UserId userId);
    boolean isGameFavouriteForUser(UserId userId, GameId gameId);
}
