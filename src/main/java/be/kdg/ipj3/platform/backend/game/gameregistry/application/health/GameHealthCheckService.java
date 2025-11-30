package be.kdg.ipj3.platform.backend.game.gameregistry.application.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.RedisHealthRepository;
import org.springframework.stereotype.Service;

@Service
public class GameHealthCheckService {

    private final RedisHealthRepository redisHealthRepository;

    public GameHealthCheckService(RedisHealthRepository redisHealthRepository) {
        this.redisHealthRepository = redisHealthRepository;
    }

    public boolean isGameOnline(GameId gameId) {
        return redisHealthRepository.isOnline(gameId)
                .orElse(false); // Default to offline if no data
    }

}
