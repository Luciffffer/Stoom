package be.kdg.ipj3.platform.backend.game.gameregistry.application.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.GameClient;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.DbGameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.Redis.RedisGameHealthCheckTask;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.RedisHealthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class GameHealthCheckScheduleExecutorService {

    private final RedisHealthRepository healthRepository;
    private final DbGameRepository games;
    private final GameClient gameClient;
    private static final Logger log = LoggerFactory.getLogger(GameHealthCheckScheduleExecutorService.class);

    public GameHealthCheckScheduleExecutorService(
            RedisHealthRepository healthRepository,
            DbGameRepository games,
            GameClient gameClient
    ) {
        this.healthRepository = healthRepository;
        this.games = games;
        this.gameClient = gameClient;
    }

    public void rebuildHealthCheckSchedule() {
        log.info("Rebuliding health check schedule from database...");
        var allGames = games.findAll();

        allGames.forEach(game ->
                healthRepository.initializeGame(game.getGameId(), game.getHealthCheckUrl())
        );

        healthRepository.markAsInitialized();
        log.info("Rebuilding health check schedule completed.");
    }

    public void checkGameHealth(RedisGameHealthCheckTask task) {
        var gameId = new GameId(task.gameId());
        boolean wasOnline = healthRepository.isOnline(gameId)
                .orElse(true);

        boolean isOnline = checkHealth(task.healthCheckUrl());

        log.debug("Health check for game {}: {}", gameId.value(), isOnline ? "ONLINE" : "OFFLINE");

        healthRepository.updateHealthStatus(gameId, isOnline);
        healthRepository.scheduleNextCheck(gameId, task.healthCheckUrl());
    }

    private boolean checkHealth(String healthCheckUrl) {
        try {
            gameClient.performHealthCheck(new URI(healthCheckUrl));
            log.debug("Health check succeeded for URL {}", healthCheckUrl);
            return true;
        } catch (Exception e) {
            log.warn("Health check failed for URL {}: {}", healthCheckUrl, e.getMessage());
            return false;
        }
    }

}
