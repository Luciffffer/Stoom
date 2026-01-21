package be.kdg.ipj3.platform.backend.game.gameregistry.application.game;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto.*;
import be.kdg.ipj3.platform.backend.game.api.events.GameRulesCreatedModuleEvent;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.*;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBot;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBotId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.user.api.FavouriteGameApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class GameRegistryService {

    private final GameRepository games;
    private static final Logger log = LoggerFactory.getLogger(GameRegistryService.class);
    private final GameImageTransferService gameImageTransferService;
    private final GameHealthRepository healthRepository;
    private final FavouriteGameApi favouriteGameApi;
    private final ApplicationEventPublisher eventPublisher;

    public GameRegistryService(
            GameRepository games,
            GameImageTransferService gameImageTransferService,
            GameHealthRepository healthRepository, FavouriteGameApi favouriteGameApi, ApplicationEventPublisher applicationEventPublisher) {
        this.games = games;
        this.gameImageTransferService = gameImageTransferService;
        this.healthRepository = healthRepository;
        this.favouriteGameApi = favouriteGameApi;
        this.eventPublisher = applicationEventPublisher;
    }

    // Get
    public Game getById(GameId id) {
        log.debug("Getting game by id: {}", id);
        return games.findById(id)
                .orElseThrow(() -> new NotFoundException("Game with id " + id.value() + " not found"));
    }

    public List<Game> getAll() {
        log.debug("Getting all games");
        return games.findAll();
    }

    @Transactional
    public List<Game> getByIds(Set<GameId> gameIds) {
        log.debug("Getting games by ids: {}", gameIds);

        return games.findAllByIds(new ArrayList<>(gameIds));
    }

    public boolean isGameFavouriteForUser(UserId userId, GameId gameId) {
        if (userId == null) {
            return false;
        }
        return favouriteGameApi.isGameFavouriteForUser(userId, gameId);
    }


    public Set<String> getFavoriteGameIdsForUser(UserId userId) {
        return userId != null
                ? Set.copyOf(favouriteGameApi.getFavouriteGameIdsForUser(userId).stream()
                .map(GameId::value)
                .toList())
                : Set.<String>of();
    }

    public List<Game> searchGames(GameQuery query) {
        log.debug("Searching games with query: {}", query);
        return games.findByQuery(query);
    }

    public List<Category> getAllCategories() {
        log.debug("Getting all categories");
        return games.findAllDistinctCategories();
    }


    // Registration

    @Transactional
    public Game register(GameRegistrationRequest gameRegistrationRequest) {
        var gameOptional = games.findById(new GameId(gameRegistrationRequest.gameId()));

        log.info("REGISTERING GAME: {} VERSION: {}", gameRegistrationRequest.gameId(), gameRegistrationRequest.version());

        Game game;
        if (gameOptional.isPresent()) {
            // Update existing game if version differs
            game = gameOptional.get();
            if (game.shouldUpdateVersion(gameRegistrationRequest.version())) {
                gameImageTransferService.deleteCurrentImages(game);
                var imageAssets = transferImages(gameRegistrationRequest);
                var achievements = createAchievements(gameRegistrationRequest);
                var aiBots = createAiBots(gameRegistrationRequest);

                var multiplayerType = gameRegistrationRequest.multiplayerType() != null
                        ? gameRegistrationRequest.multiplayerType()
                        : MultiplayerType.ONLINE;

                game.updateToNewVersion(
                        gameRegistrationRequest.version(),
                        gameRegistrationRequest.baseUrl(),
                        gameRegistrationRequest.healthCheckUrl(),
                        gameRegistrationRequest.frontendPlayMountUrl(),
                        multiplayerType,
                        new GameInformation(
                                gameRegistrationRequest.gameSpecs().title(),
                                gameRegistrationRequest.gameSpecs().description(),
                                gameRegistrationRequest.gameSpecs().publisher(),
                                gameRegistrationRequest.gameSpecs().playerCount(),
                                imageAssets,
                                gameRegistrationRequest.gameSpecs().categories().stream()
                                        .map(Category::new)
                                        .collect(Collectors.toSet()),
                                new Money(gameRegistrationRequest.gameSpecs().price()),
                                game.getGameInformation().rulesDocumentId() // remain the same
                        ),
                        achievements,
                        aiBots,
                        gameRegistrationRequest.supportsPlayerStats() != null ? gameRegistrationRequest.supportsPlayerStats() : false,
                        gameRegistrationRequest.supportsMatchReviews() != null ? gameRegistrationRequest.supportsMatchReviews() : false
                );
            }
        } else {
            // Create new game
            game = createNewGame(gameRegistrationRequest);
        }

        games.save(game);

        healthRepository.initializeGame(game.getGameId(), game.getHealthCheckUrl());

        log.info("publishing GameRulesCreatedModuleEvent for game {} with document {}", game.getGameId().value(), game.getGameInformation().rulesDocumentId());
        eventPublisher.publishEvent(
                new GameRulesCreatedModuleEvent(
                        game.getGameId(),
                        gameRegistrationRequest.gameRules(),
                        game.getGameInformation().rulesDocumentId())
        );

        return game;
    }

    private Game createNewGame(GameRegistrationRequest gameRegistrationRequest) {
        var imageAssets = transferImages(gameRegistrationRequest);

        var multiplayerType = gameRegistrationRequest.multiplayerType() != null
                ? gameRegistrationRequest.multiplayerType()
                : MultiplayerType.ONLINE;

        return new Game(
                new GameId(gameRegistrationRequest.gameId()),
                gameRegistrationRequest.version(),
                gameRegistrationRequest.baseUrl(),
                gameRegistrationRequest.healthCheckUrl(),
                gameRegistrationRequest.frontendPlayMountUrl(),
                multiplayerType,
                new GameInformation(
                        gameRegistrationRequest.gameSpecs().title(),
                        gameRegistrationRequest.gameSpecs().description(),
                        gameRegistrationRequest.gameSpecs().publisher(),
                        gameRegistrationRequest.gameSpecs().playerCount(),
                        imageAssets,
                        gameRegistrationRequest.gameSpecs().categories().stream()
                                .map(Category::new)
                                .collect(Collectors.toSet()),
                        new Money(gameRegistrationRequest.gameSpecs().price()),
                        gameRegistrationRequest.gameRules()
                ),
                createAchievements(gameRegistrationRequest),
                createAiBots(gameRegistrationRequest),
                gameRegistrationRequest.supportsPlayerStats() != null ? gameRegistrationRequest.supportsPlayerStats() : false,
                gameRegistrationRequest.supportsMatchReviews() != null ? gameRegistrationRequest.supportsMatchReviews() : false
        );
    }

    private GameInformation.ImageAssets transferImages(GameRegistrationRequest gameRegistrationRequest) {
        String coverPath = gameImageTransferService.downloadAndTransfer(
                gameRegistrationRequest.gameSpecs().coverImageUrl(),
                new GameId(gameRegistrationRequest.gameId()),
                GameImageTransferService.ImageType.COVER
        );

        String bannerPath = gameImageTransferService.downloadAndTransfer(
                gameRegistrationRequest.gameSpecs().bannerImageUrl(),
                new GameId(gameRegistrationRequest.gameId()),
                GameImageTransferService.ImageType.BANNER
        );

        List<String> screenshotPaths = gameRegistrationRequest.gameSpecs().screenshotUrls().stream()
                .map(url -> gameImageTransferService.downloadAndTransfer(
                        url,
                        new GameId(gameRegistrationRequest.gameId()),
                        GameImageTransferService.ImageType.SCREENSHOT
                ))
                .toList();

        return new GameInformation.ImageAssets(
                coverPath,
                bannerPath,
                screenshotPaths
        );
    }

    private List<Achievement> createAchievements(GameRegistrationRequest gameRegistrationRequest) {
        // Needed for image transfer

        List<Achievement> achievements = new ArrayList<>();

        for (var achievementRequest : gameRegistrationRequest.achievements()) {
            var achievementPath = gameImageTransferService.downloadAndTransfer(
                    achievementRequest.iconUrl(),
                    new GameId(gameRegistrationRequest.gameId()),
                    GameImageTransferService.ImageType.ACHIEVEMENT_ICON
            );
            Achievement achievement = new Achievement(
                    new AchievementId(achievementRequest.id()),
                    achievementRequest.name(),
                    achievementRequest.description(),
                    achievementPath
            );
            achievements.add(achievement);
        }

        return achievements;
    }

    private List<AiBot> createAiBots(GameRegistrationRequest gameRegistrationRequest) {
        List<AiBot> aiBots = new ArrayList<>();

        var supportedAiBots = gameRegistrationRequest.supportedAiBots();
        if (supportedAiBots == null) {
            return aiBots;
        }

        for (var aiBotRequest : supportedAiBots) {
            var aiBotIconPath = gameImageTransferService.downloadAndTransfer(
                    aiBotRequest.iconUrl(),
                    new GameId(gameRegistrationRequest.gameId()),
                    GameImageTransferService.ImageType.AI_BOT_ICON);
            AiBot aiBot = new AiBot(
                    new AiBotId(aiBotRequest.id()),
                    aiBotRequest.difficultyLevel(),
                    aiBotIconPath,
                    aiBotRequest.order());
            aiBots.add(aiBot);
        }

        return aiBots;
    }
}
