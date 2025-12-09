package be.kdg.ipj3.platform.backend.game.gameregistry.application.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import org.springframework.stereotype.Service;

@Service
public class GameHealthCheckService {

    private final GameHealthRepository healthRepository;

    public GameHealthCheckService(GameHealthRepository healthRepository) {
        this.healthRepository = healthRepository;
    }

    public boolean isGameOnline(GameId gameId) {
        return healthRepository.isOnline(gameId)
                .orElse(false); // Default to offline if no data
    }

    public void updateGameHealthStatus(GameId gameId, boolean isOnline) {
        healthRepository.updateHealthStatus(gameId, isOnline);
    }

}
