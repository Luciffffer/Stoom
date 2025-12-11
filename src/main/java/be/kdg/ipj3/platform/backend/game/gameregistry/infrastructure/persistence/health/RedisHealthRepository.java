package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthCheckTask;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.*;

@Repository
public class RedisHealthRepository implements GameHealthRepository {

    private static final String HEALTH_STATUS_KEY_PREFIX = "game:health:status:";
    private static final String LAST_CHECK_KEY_PREFIX = "game:health:lastcheck:";
    private static final String HEALTH_URL_KEY = "game:health:urls";
    private static final String GAMES_TO_CHECK_KEY = "game:health:pending";
    private static final String INITIALIZED_FLAG_KEY = "game:health:initialized";

    private static final Logger log = LoggerFactory.getLogger(RedisHealthRepository.class);

    private final StringRedisTemplate redisTemplate;

    public RedisHealthRepository(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    public boolean isInitialized() {
        return redisTemplate.hasKey(INITIALIZED_FLAG_KEY);
    }

    public void markAsInitialized() {
        redisTemplate.opsForValue().set(INITIALIZED_FLAG_KEY, "true");
        log.debug("Marked health repository as initialized");
    }

    public void initializeGame(GameId gameId, String healthCheckUrl) {
        String gameKey = gameId.value();
        String lastCheckKey = lastCheckKey(gameId);
        String statusKey = statusKey(gameId);

        redisTemplate.opsForValue().set(statusKey, "true");

        redisTemplate.opsForValue().set(lastCheckKey, LocalDateTime.now().toString());

        redisTemplate.opsForHash().put(HEALTH_URL_KEY, gameKey, healthCheckUrl);

        redisTemplate.opsForZSet().add(
                GAMES_TO_CHECK_KEY,
                gameKey,
                System.currentTimeMillis()
        );

        log.debug("Initialized health tracking for game {}", gameId.value());
    }

    public Optional<Boolean> isOnline(GameId gameId) {
        String status = redisTemplate.opsForValue().get(statusKey(gameId));
        return Optional.ofNullable(status).map(Boolean::parseBoolean);
    }

    public void updateHealthStatus(GameId gameId, boolean online) {
        String statusKey = statusKey(gameId);
        String lastCheckKey = lastCheckKey(gameId);

        redisTemplate.opsForValue().set(statusKey, String.valueOf(online));
        redisTemplate.opsForValue().set(lastCheckKey, LocalDateTime.now().toString());
    }

    public List<GameHealthCheckTask> getGamesRequiringHealthCheck() {
        long twoMinutesAgo = System.currentTimeMillis() - (2 * 60 * 1000);

        Set<String> gameIds = redisTemplate.opsForZSet().rangeByScore(
                GAMES_TO_CHECK_KEY,
                0,
                twoMinutesAgo
        );

        if (gameIds == null || gameIds.isEmpty()) {
            return List.of();
        }

        return gameIds.stream()
                .map(gameId -> {
                    String healthUrl = (String) redisTemplate.opsForHash().get(HEALTH_URL_KEY, gameId);
                    return new GameHealthCheckTask(gameId, healthUrl);
                })
                .filter(task -> task.healthCheckUrl() != null)
                .toList();
    }

    public void scheduleNextCheck(GameId gameId, String healthCheckUrl) {
        long nextCheckTime = System.currentTimeMillis() + (3 * 60 * 1000);

        redisTemplate.opsForHash().put(HEALTH_URL_KEY, gameId.value(), healthCheckUrl);
        redisTemplate.opsForZSet().add(
                GAMES_TO_CHECK_KEY,
                gameId.value() + ":" + healthCheckUrl,
                nextCheckTime
        );
    }

    public long countGames() {
        Long size = redisTemplate.opsForZSet().size(GAMES_TO_CHECK_KEY);
        return size != null ? size : 0L;
    }

    private String statusKey(GameId gameId) {
        return HEALTH_STATUS_KEY_PREFIX + gameId.value();
    }

    private String lastCheckKey(GameId gameId) {
        return LAST_CHECK_KEY_PREFIX + gameId.value();
    }

}
