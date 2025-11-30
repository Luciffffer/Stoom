package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.scheduling;

import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckScheduleExecutorService;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.DbGameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.Redis.RedisGameHealthCheckTask;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.RedisHealthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameHealthCheckScheduler {

    private final RedisHealthRepository healthRepository;
    private final GameHealthCheckScheduleExecutorService executorService;
    private static final Logger log = LoggerFactory.getLogger(GameHealthCheckScheduler.class);
    private final DbGameRepository gameRepository;

    public GameHealthCheckScheduler(
            RedisHealthRepository healthRepository,
            GameHealthCheckScheduleExecutorService executorService,
            DbGameRepository gameRepository) {
        this.healthRepository = healthRepository;
        this.executorService = executorService;
        this.gameRepository = gameRepository;
    }

    @Scheduled(fixedRate = 30000) // every 30 seconds
    public void performScheduledHealthChecks() {
        log.debug("Performing health checks");

        List<RedisGameHealthCheckTask> tasksToCheck =
                healthRepository.getGamesRequiringHealthCheck();

        if (tasksToCheck.isEmpty() && !healthRepository.isInitialized()) {
            log.warn("No games in Redis and not initialized - rebuilding from database");
            executorService.rebuildHealthCheckSchedule();
            return;
        }

        log.debug("Performing health checks for {} games", tasksToCheck.size());
        tasksToCheck.parallelStream().forEach(executorService::checkGameHealth);
    }

    @Scheduled(cron = "0 0 * * * *") // Every hour
    public void validateHealthCheckCoverage() {
        log.debug("Validating health check coverage...");

        long gamesInDb = gameRepository.count();
        long gamesInRedis = healthRepository.countGames();

        if (gamesInDb != gamesInRedis) {
            log.warn("Mismatch detected: {} games in DB, {} in Redis. Rebuilding...",
                    gamesInDb, gamesInRedis);
            executorService.rebuildHealthCheckSchedule();
        }
    }

}
