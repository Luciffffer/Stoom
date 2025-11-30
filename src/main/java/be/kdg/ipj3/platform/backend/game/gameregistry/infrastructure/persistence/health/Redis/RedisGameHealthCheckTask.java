package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.health.Redis;

public record RedisGameHealthCheckTask(
        String gameId,
        String healthCheckUrl
) {
}
