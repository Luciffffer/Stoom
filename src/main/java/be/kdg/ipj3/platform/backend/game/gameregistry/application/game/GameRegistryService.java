package be.kdg.ipj3.platform.backend.game.gameregistry.application.game;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class GameRegistryService {

    private final GameRepository games;
    private static final Logger log = LoggerFactory.getLogger(GameRegistryService.class);

    public GameRegistryService(
            GameRepository games
    ) {
        this.games = games;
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

    // Registration

    @Transactional
    public Game register(GameRegistrationRequest gameRegistrationRequest) {
        var gameOptional = games.findById(new GameId(gameRegistrationRequest.gameId()));

        Game game;
        if (gameOptional.isPresent()) {
            // Update existing game if version differs
            game = gameOptional.get();
            game.updateToNewVersion(
                    gameRegistrationRequest.version(),
                    gameRegistrationRequest.apiBaseUrl(),
                    gameRegistrationRequest.healthCheckUrl(),
                    new GameInformation(
                            gameRegistrationRequest.gameSpecs().title(),
                            gameRegistrationRequest.gameSpecs().description(),
                            gameRegistrationRequest.gameSpecs().publisher()
                    )
            );
        } else {
            // Create new game
            game = createNewGame(gameRegistrationRequest);
        }

        games.save(game);
        return game;
    }

    private Game createNewGame(GameRegistrationRequest gameRegistrationRequest) {
        return new Game(
                new GameId(gameRegistrationRequest.gameId()),
                gameRegistrationRequest.version(),
                gameRegistrationRequest.apiBaseUrl(),
                gameRegistrationRequest.healthCheckUrl(),
                new GameInformation(
                        gameRegistrationRequest.gameSpecs().title(),
                        gameRegistrationRequest.gameSpecs().description(),
                        gameRegistrationRequest.gameSpecs().publisher()
                )
        );
    }

}
