package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.common.infrastructure.idempotency.IdempotencyStore;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameQuery;
import be.kdg.ipj3.platform.backend.user.internalapi.FavouriteGameApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/games")
public class GameRestController {

    private final GameRegistryService games;
    private final IdempotencyStore idempotencyStore;
    private final ObjectMapper objectMapper;
    private final PublicFileManager publicFileManager;
    private final GameHealthCheckService healthChecks;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    private final FavouriteGameApi favouriteGameApi;

    private static final Logger log = LoggerFactory.getLogger(GameRestController.class);

    public GameRestController(
            GameRegistryService games,
            IdempotencyStore idempotencyStore,
            ObjectMapper objectMapper,
            PublicFileManager publicFileManager,
            GameHealthCheckService healthChecks, AuthenticatedUserProvider authenticatedUserProvider, FavouriteGameApi favouriteGameApi
    ) {
        this.games = games;
        this.idempotencyStore = idempotencyStore;
        this.objectMapper = objectMapper;
        this.publicFileManager = publicFileManager;
        this.healthChecks = healthChecks;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.favouriteGameApi = favouriteGameApi;
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('game')")
    public ResponseEntity<String> registerGame(
            @Valid @RequestBody GameRegistrationRequest gameRegistrationRequest
    ) throws Exception {
        String key = "game:idempotency:" + gameRegistrationRequest.gameId() + ":" + gameRegistrationRequest.version();

        var cached = idempotencyStore.get(key);
        if (cached.isPresent()) {
            log.info("Idempotent response served for key: {}", key);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(cached.get());
        }

        var game = games.register(gameRegistrationRequest);
        String json = objectMapper.writeValueAsString(GameDto.fromDomain(game, true, publicFileManager, false));

        idempotencyStore.put(key, json);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(json);
    }

    @GetMapping
    public ResponseEntity<List<GameDto>> getAllGames() {
        var gamesList = games.getAll();

        // Get user ID if authenticated
        var userId = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .orElse(null);

        // Fetch favourites once if user is logged in
        var favouriteIds = userId != null
                ? Set.copyOf(favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                .map(GameId::value)
                .toList())
                : Set.<String>of();

        // Map to DTOs
        var dtos = gamesList.stream()
                .map(game -> GameDto.fromDomain(
                        game,
                        healthChecks.isGameOnline(game.getGameId()),
                        publicFileManager,
                        favouriteIds.contains(game.getGameId().value())
                ))
                .toList();

        return ResponseEntity.ok(dtos);
    }


    @GetMapping("/search")
    public ResponseEntity<List<GameDto>> searchGames(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<String> category,
            @RequestParam(defaultValue = "NEWEST") String sort
    ) {
        var searchTerm = query != null && !query.isBlank()
                ? Optional.of(query)
                : Optional.<String>empty();

        var categorySet = category != null && !category.isEmpty()
                ? category.stream()
                    .map(Category::new)
                    .collect(Collectors.toSet())
                : Set.<Category>of();

        var sortOrder = switch(sort.toUpperCase()) {
            case "TITLE_ASC", "A-Z", "AZ" -> GameQuery.SortOrder.TITLE_ASC;
            case "TITLE_DESC", "Z-A", "ZA" -> GameQuery.SortOrder.TITLE_DESC;
            case "OLDEST", "DATE_ASC" -> GameQuery.SortOrder.OLDEST;
            default -> GameQuery.SortOrder.NEWEST;
        };

        var gameQuery = new GameQuery(
                searchTerm,
                categorySet,
                sortOrder
        );

        // Fetch all games
        var gamesList = games.searchGames(gameQuery);

        // Get user ID if authenticated
        var userId = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .orElse(null);

        // Fetch favourites once if user is logged in
        var favouriteIds = userId != null
                ? Set.copyOf(favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                .map(GameId::value)
                .toList())
                : Set.<String>of();

        // Map to DTOs
        var dtos = gamesList.stream()
                .map(game -> GameDto.fromDomain(
                        game,
                        healthChecks.isGameOnline(game.getGameId()),
                        publicFileManager,
                        favouriteIds.contains(game.getGameId().value())
                ))
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{gameId}")
    public ResponseEntity<GameDto> getGame(@PathVariable String gameId) {
        var id = new GameId(gameId);
        var game = games.getById(id);

        boolean isFavourite = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .map(userId -> favouriteGameApi.isGameFavouriteForUser(userId, id))
                .orElse(false);

        return ResponseEntity.ok(GameDto.fromDomain(
                game,
                healthChecks.isGameOnline(id),
                publicFileManager,
                isFavourite
        ));
    }


    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(games.getAllCategories().stream()
                .map(Category::name)
                .toList());
    }

}
