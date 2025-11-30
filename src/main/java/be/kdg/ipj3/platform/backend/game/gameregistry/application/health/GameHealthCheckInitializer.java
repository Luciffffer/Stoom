package be.kdg.ipj3.platform.backend.game.gameregistry.application.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class GameHealthCheckInitializer {

    private final GameRepository gameRepository;
    private final GameHealthRepository healthRepository;
    private static final Logger log = LoggerFactory.getLogger(GameHealthCheckInitializer.class);

    public GameHealthCheckInitializer(
            GameRepository gameRepository,
            GameHealthRepository healthRepository
    ) {
        this.gameRepository = gameRepository;
        this.healthRepository = healthRepository;
    }

    /**
     * Initializes health checks for all games upon application startup.
     * If the health repository is already initialized, it skips the process.
     */
    @EventListener(ApplicationReadyEvent.class)
    public void initializeHealthChecksOnStartup() {
        log.info("Initializing Game Health Checks on Startup");

        if (healthRepository.isInitialized()) {
            log.info("Health checks already initialized. Skipping initialization.");
            return;
        }

        var allGames = gameRepository.findAll();
        allGames.forEach(game ->
                healthRepository.initializeGame(game.getGameId(), game.getHealthCheckUrl())
        );

        healthRepository.markAsInitialized();
        log.info("Initialized health checks for {} games", allGames.size());
    }

}
