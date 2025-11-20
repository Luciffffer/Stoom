package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;

@AggregateRoot
public class Game extends be.kdg.ipj3.platform.backend.common.domain.AggregateRoot {

    @Identity
    private final GameId gameId;

    // General game information
    // Always keep this up to date with latest version from instances
    private GameInformation gameInformation;

    private Double latestVersion;
    private LocalDateTime registeredAt;
    private LocalDateTime lastUpdatedAt;

    public Game(
            final GameId gameId,
            final GameInformation gameInformation,
            final Double latestVersion
    ) {
        this.gameId = gameId;
        this.gameInformation = gameInformation;
        this.latestVersion = latestVersion;
        this.registeredAt = LocalDateTime.now();
        this.lastUpdatedAt = LocalDateTime.now();
    }

    public Game(
            final GameId gameId,
            final GameInformation gameInformation,
            final Double latestVersion,
            final LocalDateTime registeredAt,
            final LocalDateTime lastUpdatedAt
    ) {
        this.gameId = gameId;
        this.gameInformation = gameInformation;
        this.latestVersion = latestVersion;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    // Setters / Updaters

    public void updateGameInformationBasedOnVersion(
            final double version,
            final String title,
            final String description
    ) {
        if (version > this.latestVersion) {
            this.latestVersion = version;
            this.gameInformation = new GameInformation(title, description);
            this.lastUpdatedAt = LocalDateTime.now();
        }
    }

    // Getters

    public GameId getGameId() {
        return gameId;
    }

    public GameInformation getGameInformation() {
        return gameInformation;
    }

    public Double getLatestVersion() {
        return latestVersion;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

}
