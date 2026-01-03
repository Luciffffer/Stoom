package be.kdg.ipj3.platform.backend.user.favourite.api.web;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.user.favourite.api.web.dtos.NewFavouriteDto;
import be.kdg.ipj3.platform.backend.user.favourite.application.FavouriteGameService;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/users/{userId}/favourites")
public class FavouriteGameRestController {

    private final FavouriteGameService favouriteGameService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public FavouriteGameRestController(FavouriteGameService favouriteGameService, AuthenticatedUserProvider authenticatedUserProvider) {
        this.favouriteGameService = favouriteGameService;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getFavouriteGames(@PathVariable("userId") UUID userId) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        List<GameDto> favourites = favouriteGameService.getFavouriteGamesForUser(new UserId(userId), authenticatedUserId);
        return ResponseEntity.ok(favourites);
    }


    @PostMapping()
    public ResponseEntity<Void> markAsFavourite(
            @PathVariable("userId") UUID userId,
            @RequestBody NewFavouriteDto newFavouriteDto
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        if (!authenticatedUserId.id().equals(userId)) {
            throw new ForbiddenException("You can only mark favourites for your own user account.");
        }

        favouriteGameService.markAsFavourite(new GameId(newFavouriteDto.gameId()), authenticatedUserId);
        return ResponseEntity.ok().build();
    }


    @DeleteMapping("/{gameId}")
    public ResponseEntity<Void> unmarkAsFavourite(
            @PathVariable("userId") UUID userId,
            @PathVariable("gameId") String gameId
    ) {
        UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());

        if (!authenticatedUserId.id().equals(userId)) {
            throw new ForbiddenException("You can only unmark favourites for your own user account.");
        }

        favouriteGameService.unmarkAsFavourite(new GameId(gameId), new UserId(userId));
        return ResponseEntity.noContent().build();
    }

}
