package be.kdg.ipj3.platform.backend.user.favourite.application;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGame;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGameId;
import be.kdg.ipj3.platform.backend.user.favourite.domain.FavouriteGameRepository;
import be.kdg.ipj3.platform.backend.user.friend.application.FriendshipService;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class FavouriteGameService {

    private static final Logger log = LogManager.getLogger(FavouriteGameService.class);
    private final FavouriteGameRepository favouriteGameRepository;
    private final UserService userService;
    private final FriendshipService friendshipService;
    private final GameApi gameApi;


    public FavouriteGameService(FavouriteGameRepository favouriteGameRepository, UserService userService, FriendshipService friendshipService, GameApi gameApi) {
        this.favouriteGameRepository = favouriteGameRepository;
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.gameApi = gameApi;
    }

    public FavouriteGame markAsFavourite(GameId gameId, UserId userId) {

        // check if not already marked as favourite
        if (favouriteGameRepository.findByGameIdAndUserId(gameId, userId).isPresent()) {
            throw new IllegalArgumentException("Game is already marked as favourite");
        }

        FavouriteGame favouriteGame = FavouriteGame.create(
                FavouriteGameId.create(),
                gameId,
                userId
        );
        favouriteGameRepository.save(favouriteGame);
        return favouriteGame;
    }

    public void unmarkAsFavourite(GameId gameId, UserId userId) {
        // search for existing favourite and delete it
        FavouriteGame favouriteGame = favouriteGameRepository.findByGameIdAndUserId(gameId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Favourite not found"));

        favouriteGameRepository.delete(favouriteGame);
    }


    public List<GameId> getFavouriteGameIdsForUser(UserId userId) {
        return favouriteGameRepository.findAllByUserId(userId)
                .stream()
                .map(FavouriteGame::getGameId)
                .toList();
    }

    public boolean hasGameAsFavourite(UserId userId, GameId gameId) {
        boolean result = favouriteGameRepository.findByGameIdAndUserId(gameId, userId).isPresent();
        log.info("User {} has game {} as favourite: {}", userId.id(), gameId.value(), result);
        return result;
    }

    public List<GameDto> getFavouriteGamesForUser(UserId requestedUserId, UserId authenticatedUserId) {
        // Check visibility
        User user = userService.getById(requestedUserId);
        Visibility visibility = user.getProfile().getFavouritesVisibility();

        if (visibility == Visibility.PRIVATE && !requestedUserId.equals(authenticatedUserId)) {
            throw new IllegalArgumentException("User's favourite games are private.");
        }

        if (visibility == Visibility.FRIENDS && !requestedUserId.equals(authenticatedUserId)) {
            // Check if they are friends
            boolean friends = friendshipService.existsBetweenUsers(requestedUserId, authenticatedUserId);
            if (!friends) {
                throw new IllegalArgumentException("User's favourite games are only visible to friends.");
            }
        }

        // Fetch favourite game IDs for the user
        var favouriteGameIds = favouriteGameRepository.findAllByUserId(requestedUserId)
                .stream()
                .map(FavouriteGame::getGameId)
                .toList();

        // Fetch game details
        return gameApi.getGamesByIds(favouriteGameIds);
    }



}
