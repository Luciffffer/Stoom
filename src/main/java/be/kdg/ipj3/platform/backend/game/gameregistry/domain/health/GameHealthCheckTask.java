package be.kdg.ipj3.platform.backend.game.gameregistry.domain.health;

public record GameHealthCheckTask(
        String gameId,
        String healthCheckUrl
) {
}
