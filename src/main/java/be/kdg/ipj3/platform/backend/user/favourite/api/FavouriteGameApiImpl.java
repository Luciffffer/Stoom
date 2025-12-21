package be.kdg.ipj3.platform.backend.user.favourite.api;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.favourite.application.FavouriteGameService;
import be.kdg.ipj3.platform.backend.user.internalapi.FavouriteGameApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FavouriteGameApiImpl implements FavouriteGameApi {

    private static final Logger log = LogManager.getLogger(FavouriteGameApiImpl.class);
    private final FavouriteGameService favouriteGameService;


    public FavouriteGameApiImpl(FavouriteGameService favouriteGameService) {
        this.favouriteGameService = favouriteGameService;
    }

    @Override
    public List<GameId> getFavouriteGameIdsForUser(UserId userId) {
        return favouriteGameService.getFavouriteGameIdsForUser(userId);
    }

    @Override
    public boolean isGameFavouriteForUser(UserId userId, GameId gameId) {
        log.info("Checking if game {} is favourite for user {}", gameId.value(), userId.id());
        return favouriteGameService.hasGameAsFavourite(userId, gameId);
    }
}