package be.kdg.ipj3.platform.backend.game.gameregistry.domain.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;

import java.util.List;
import java.util.Optional;

public interface GameHealthRepository {
    boolean isInitialized();
    void markAsInitialized();
    void initializeGame(GameId gameId, String healthCheckUrl);
    Optional<Boolean> isOnline(GameId gameId);
    void updateHealthStatus(GameId gameId, boolean online);
    List<GameHealthCheckTask> getGamesRequiringHealthCheck();
    void scheduleNextCheck(GameId gameId, String healthCheckUrl);
    long countGames();
}
