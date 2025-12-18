package be.kdg.ipj3.platform.backend.game.gameregistry.api;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameApiImpl implements GameApi {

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
                        publicFileManager, true))
                .toList();
    }

}
