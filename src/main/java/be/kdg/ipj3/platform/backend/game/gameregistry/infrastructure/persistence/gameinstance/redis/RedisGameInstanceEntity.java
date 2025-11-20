package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.gameinstance.redis;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstance;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance.GameInstanceId;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.index.Indexed;

import java.time.Instant;
import java.util.UUID;

@RedisHash(value = "gameInstance", timeToLive = 300) // TTL of 60 seconds
public class RedisGameInstanceEntity {

    @Id
    private UUID id;

    @Indexed
    private String gameId;

    private String host;
    private int port;
    private Double version;
    private Instant lastHeartbeat;
    private boolean online;

    public RedisGameInstanceEntity() { } // For Redis

    public RedisGameInstanceEntity(
            final UUID id,
            final String gameId,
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

    // Mapping methods

    public GameInstance toDomain() {
        return new GameInstance(
                new GameInstanceId(this.id),
                new GameId(this.gameId),
                this.host,
                this.port,
                this.version,
                this.lastHeartbeat,
                this.online
        );
    }

    public static RedisGameInstanceEntity fromDomain(GameInstance gameInstance) {
        return new RedisGameInstanceEntity(
                gameInstance.getId().value(),
                gameInstance.getGameId().value(),
                gameInstance.getHost(),
                gameInstance.getPort(),
                gameInstance.getVersion(),
                gameInstance.getLastHeartbeat(),
                gameInstance.isOnline()
        );
    }

}
