package be.kdg.ipj3.platform.backend.game.gameregistry.api;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameApiImpl implements GameApi {

    private static final Logger log = LogManager.getLogger(GameApiImpl.class);
    private final GameRepository gameRepository;
    private final PublicFileManager publicFileManager;
    private final GameHealthCheckService healthChecks;


    public GameApiImpl(GameRepository gameRepository, PublicFileManager publicFileManager, GameHealthCheckService healthChecks) {
        this.gameRepository = gameRepository;
        this.publicFileManager = publicFileManager;
        this.healthChecks = healthChecks;
    }

    @Override
    public boolean isValidAiTypeId(String gameId, String aiTypeId) {
        var gameOpt = gameRepository.findById(new GameId(gameId));

        if (gameOpt.isEmpty()) {
            return false;
        }

        var game = gameOpt.get();
        return game.getSupportedAiBots().stream()
                .anyMatch(aiBot -> aiBot.id().value().equals(aiTypeId));
    }

    @Override
    public List<GameDto> getGamesByIds(List<GameId> gameIds) {
        List<Game> games = gameRepository.findAllByIds(gameIds);
        return games
                .stream()
                .map(game -> GameDto.fromDomain(
                        game,
                        healthChecks.isGameOnline(game.getGameId()),
                        publicFileManager, false))
                .toList();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    public void updateGameRulesDocumentId(GameId gameId, String documentId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game with id " + gameId.value() + " not found"));

        log.info("Game found: {}", game);

        // Create a new GameInformation with updated rulesDocumentId
        var oldInfo = game.getGameInformation();
        var updatedInfo = new GameInformation(
                oldInfo.title(),
                oldInfo.description(),
                oldInfo.publisher(),
                oldInfo.playerCount(),
                oldInfo.imageAssets(),
                oldInfo.categories(),
                oldInfo.price(),
                documentId // new rulesDocumentId
        );
        game.updateGameInformation(updatedInfo);

        gameRepository.saveAndFlush(game);

        log.info("Saving updated game information for game {}", game);
        log.info("Updated rulesDocumentId for game {} to {}", gameId.value(), documentId);
    }

    @Override
    public GameDto getGameById(GameId gameId) {
        Game game = gameRepository.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game with id " + gameId.value() + " not found"));

        return GameDto.fromDomain(
                game,
                healthChecks.isGameOnline(game.getGameId()),
                publicFileManager, false);
    }
}
