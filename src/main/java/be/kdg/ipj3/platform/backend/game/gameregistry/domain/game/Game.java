package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.Set;

@AggregateRoot
public class Game extends be.kdg.ipj3.platform.backend.common.domain.AggregateRoot {

    @Identity
    private final GameId gameId;

    private int version;
    private String baseUrl;
    private String healthCheckUrl;
    private GameInformation gameInformation;

    private LocalDateTime registeredAt;
    private LocalDateTime lastUpdatedAt;
    private boolean online;

    private Set<Category> categories;

    public Game(
            final GameId gameId,
            final int version,
            final String baseUrl,
            final String healthCheckUrl,
            final GameInformation gameInformation
    ) {
        this.gameId = gameId;
        this.version = version;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.gameInformation = gameInformation;
        this.registeredAt = LocalDateTime.now();
        this.lastUpdatedAt = LocalDateTime.now();
        this.online = true;
    }

    public Game(
            final GameId gameId,
            final int version,
            final String baseUrl,
            final String healthCheckUrl,
            final GameInformation gameInformation,
            final LocalDateTime registeredAt,
            final LocalDateTime lastUpdatedAt,
            final boolean online,
            final Set<Category> categories
    ) {
        this.gameId = gameId;
        this.version = version;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.gameInformation = gameInformation;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.online = online;
        this.categories = categories;
    }

    // Setters / Updaters

    public void updateToNewVersion(
            final int newVersion,
            final String newBaseUrl,
            final String newHealthCheckUrl,
            final GameInformation newGameInformation
    ) {
        if (this.version >= newVersion) {
            return; // No update needed
        }
        this.version = newVersion;
        this.baseUrl = newBaseUrl;
        this.healthCheckUrl = newHealthCheckUrl;
        this.gameInformation = newGameInformation;
        this.lastUpdatedAt = LocalDateTime.now();
    }

    // Getters

    public GameId getGameId() {
        return gameId;
    }

    public int getVersion() {
        return version;
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public String getHealthCheckUrl() {
        return healthCheckUrl;
    }

    public GameInformation getGameInformation() {
        return gameInformation;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean shouldUpdateVersion(int newVersion) {
        return this.version < newVersion;
    }

}
