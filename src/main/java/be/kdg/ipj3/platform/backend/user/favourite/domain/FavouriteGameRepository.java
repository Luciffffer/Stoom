package be.kdg.ipj3.platform.backend.user.favourite.domain;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.util.List;
import java.util.Optional;

public interface FavouriteGameRepository {
    void save(FavouriteGame favouriteGame);
    Optional<FavouriteGame> findById(FavouriteGameId favouriteGameId);
    Optional<FavouriteGame> findByGameIdAndUserId(GameId gameId, UserId userId);
    List<FavouriteGame> findAllByUserId(UserId userId);
    void delete(FavouriteGame favouriteGame);
}
