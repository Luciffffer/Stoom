package be.kdg.ipj3.platform.backend.game.gameregistry.api.web;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto.LeaderboardResponse;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameServiceFacade;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.common.infrastructure.idempotency.IdempotencyStore;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameQuery;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.LeaderboardDto;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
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
    private final GameServiceFacade gameServiceFacade;
    private final IdempotencyStore idempotencyStore;
    private final ObjectMapper objectMapper;
    private final PublicFileManager publicFileManager;
    private final GameHealthCheckService healthChecks;
    private final AuthenticatedUserProvider authenticatedUserProvider;


    private static final Logger log = LoggerFactory.getLogger(GameRestController.class);
    private final UserApi userApi;

    public GameRestController(
            GameRegistryService games,
            GameServiceFacade gameServiceFacade,
            IdempotencyStore idempotencyStore,
            ObjectMapper objectMapper,
            PublicFileManager publicFileManager,
            GameHealthCheckService healthChecks, AuthenticatedUserProvider authenticatedUserProvider,
            UserApi userApi) {
        this.games = games;
        this.gameServiceFacade = gameServiceFacade;
        this.idempotencyStore = idempotencyStore;
        this.objectMapper = objectMapper;
        this.publicFileManager = publicFileManager;
        this.healthChecks = healthChecks;
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.userApi = userApi;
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
        var favouriteIds = games.getFavoriteGameIdsForUser(userId);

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
            @RequestParam(value = "categories[]", required = false) List<String> category,
            @RequestParam(defaultValue = "NEWEST") String sort,
            @RequestParam(required = false) boolean favouriteCategory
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

        // Get user ID if authenticated
        var userId = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .orElse(null);

        var favouriteIds = games.getFavoriteGameIdsForUser(userId);


        var gameQuery = new GameQuery(
                searchTerm,
                categorySet,
                sortOrder,
                favouriteCategory,
                favouriteIds
        );

        // Fetch all games
        var gamesList = games.searchGames(gameQuery);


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

        var userId = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .orElse(null);

        boolean isFavourite = games.isGameFavouriteForUser(userId, id);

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

    @GetMapping("/{gameId}/leaderboard")
    public ResponseEntity<LeaderboardResponse> getGameLeaderboard(
            @PathVariable String gameId,
            @RequestParam(defaultValue = "10") long limit,
            @RequestParam(defaultValue = "0") long offset
    ) {
        var userId = authenticatedUserProvider.getUserIdNullSafe();
        var id = new GameId(gameId);

        var leaderboard = gameServiceFacade.getGameLeaderboard(
                id,
                userId != null ? new UserId(userId) : null,
                limit,
                offset
        );

        var users = leaderboard.users().stream()
                .map(userDto -> new LeaderboardResponse.LeaderboardEntry(
                        userApi.getUserById(userDto.userId()),
                        userDto.score(),
                        userDto.rank()
                ))
                .toList();

        if (users.size() != leaderboard.users().size()) {
            log.warn("Some users in the leaderboard could not be found in the User API");
        }

        UserDto requestingUser = null;
        if (leaderboard.requestingUser() != null) {
            requestingUser = userApi.getUserById(leaderboard.requestingUser().userId());
        }

        return ResponseEntity.ok(new LeaderboardResponse(
                users,
                leaderboard.totalUsers(),
                leaderboard.limit(),
                leaderboard.offset(),
                requestingUser != null ? new LeaderboardResponse.LeaderboardEntry(
                        requestingUser,
                        leaderboard.requestingUser().score(),
                        leaderboard.requestingUser().rank()
                ) : null
        ));
    }

}
