package be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

import java.time.Instant;
import java.time.LocalDateTime;

// In dev, refers to individual service instances of a game
// In k8s, refers to service deployments of a game

// TODO: Add k8s implementation for game discovery and management

@Entity
public class GameInstance {

    @Identity
    private final GameInstanceId id;

    private final GameId gameId;

    private String host;
    private int port;
    private Double version;
    private Instant lastHeartbeat;
    private boolean online;

    public GameInstance(
            final GameInstanceId id,
            final GameId gameId,
            final String host,
            final int port,
            final Double version
    ) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.port = port;
        this.version = version;
        this.lastHeartbeat = Instant.now();
        this.online = true;
    }

    public GameInstance(
            final GameInstanceId id,
            final GameId gameId,
            final String host,
            final int port,
            final Double version,
            final Instant lastHeartbeat,
            final boolean online
    ) {
        this.id = id;
        this.gameId = gameId;
        this.host = host;
        this.port = port;
        this.version = version;
        this.lastHeartbeat = lastHeartbeat;
        this.online = online;
    }

    // Getters

    public GameInstanceId getId() {
        return id;
    }

    public GameId getGameId() {
        return gameId;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public Double getVersion() {
        return version;
    }

    public Instant getLastHeartbeat() {
        return lastHeartbeat;
    }

    public boolean isOnline() {
        return online;
    }

}
