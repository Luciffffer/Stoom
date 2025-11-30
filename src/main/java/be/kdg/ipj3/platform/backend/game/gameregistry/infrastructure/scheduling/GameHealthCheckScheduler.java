package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.scheduling;

import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckScheduleExecutorService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthCheckTask;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class GameHealthCheckScheduler {

    private final GameHealthRepository healthRepository;
    private final GameHealthCheckScheduleExecutorService executorService;
    private static final Logger log = LoggerFactory.getLogger(GameHealthCheckScheduler.class);
    private final GameRepository gameRepository;

    public GameHealthCheckScheduler(
            GameHealthRepository healthRepository,
            GameHealthCheckScheduleExecutorService executorService,
            GameRepository gameRepository) {
        this.healthRepository = healthRepository;
        this.executorService = executorService;
        this.gameRepository = gameRepository;
    }

    /**
     * Performs scheduled health checks for games that require it.
     * This method runs every 30 seconds and checks the health status
     * of games that are due for a health check.
     */
    @Scheduled(fixedRate = 30000) // every 30 seconds
    public void performScheduledHealthChecks() {
        log.debug("Performing health checks");

        List<GameHealthCheckTask> tasksToCheck =
                healthRepository.getGamesRequiringHealthCheck();

        if (tasksToCheck.isEmpty() && !healthRepository.isInitialized()) {
            log.warn("No games in Redis and not initialized - rebuilding from database");
            executorService.rebuildHealthCheckSchedule();
            return;
        }

        log.debug("Performing health checks for {} games", tasksToCheck.size());
        tasksToCheck.parallelStream().forEach(executorService::checkGameHealth);
    }

    /**
     * Validates that the number of games in the health check repository matches
     * the number of games in the main game repository. If there is a mismatch,
     * it triggers a rebuild of the health check schedule.
     */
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
