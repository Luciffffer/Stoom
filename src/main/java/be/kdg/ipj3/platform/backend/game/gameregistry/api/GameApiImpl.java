package be.kdg.ipj3.platform.backend.game.gameregistry.api;

import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import org.springframework.stereotype.Service;

@Service
public class GameApiImpl implements GameApi {

    private final GameRepository gameRepository;

    public GameApiImpl(GameRepository gameRepository) {
        this.gameRepository = gameRepository;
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
}
