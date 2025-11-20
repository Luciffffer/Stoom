package be.kdg.ipj3.platform.backend.game.gameregistry.application.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstance;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstanceId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameRegistryService {

    private final GameRepository games;
    private final GameInstanceRepository gameInstances;

    public GameRegistryService(
            GameRepository games,
            GameInstanceRepository gameInstances
    ) {
        this.games = games;
        this.gameInstances = gameInstances;
    }

    @Transactional
    public Game register(GameRegistrationRequest gameRegistrationRequest) {
        var game = games.findById(new GameId(gameRegistrationRequest.gameSpecs().gameId()))
                .orElseGet(() -> createNewGame(gameRegistrationRequest));

        var existingGameInstance = gameInstances.findById(
                new GameInstanceId(gameRegistrationRequest.instanceId()));

        var instance = existingGameInstance
                .orElseGet(() -> createNewGameInstance(gameRegistrationRequest));

        // Update game's current information if needed
        game.updateGameInformationBasedOnVersion(
                gameRegistrationRequest.gameSpecs().version(),
                gameRegistrationRequest.gameSpecs().title(),
                gameRegistrationRequest.gameSpecs().description()
        );

        gameInstances.save(instance);
        games.save(game);
        return game;
    }

    @Transactional
    public List<GameInstance> getAllInstancesForGame(GameId gameId) {
        return gameInstances.findByGameId(gameId);
    }

    private Game createNewGame(GameRegistrationRequest gameRegistrationRequest) {
        return new Game(
                new GameId(gameRegistrationRequest.gameSpecs().gameId()),
                new GameInformation(
                        gameRegistrationRequest.gameSpecs().title(),
                        gameRegistrationRequest.gameSpecs().description()
                ),
                gameRegistrationRequest.gameSpecs().version()
        );
    }

    private GameInstance createNewGameInstance(GameRegistrationRequest gameRegistrationRequest) {
        return new GameInstance(
                new GameInstanceId(gameRegistrationRequest.instanceId()),
                new GameId(gameRegistrationRequest.gameSpecs().gameId()),
                gameRegistrationRequest.host(),
                gameRegistrationRequest.port(),
                gameRegistrationRequest.gameSpecs().version()
        );
    }

}
