package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "games")
public class JpaGameEntity {

    @Id
    private String id;

    @Embedded
    private JpaGameInformationEmbeddable information;

    @Column(nullable = false)
    private String apiBaseUrl;

    @Column(nullable = false)
    private String healthCheckUrl;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    @Column(nullable = false)
    private boolean online;

    protected JpaGameEntity() { } // For JPA

    public JpaGameEntity(
            String id,
            JpaGameInformationEmbeddable information,
            String apiBaseUrl,
            String healthCheckUrl,
            int version,
            LocalDateTime registeredAt,
            LocalDateTime lastUpdatedAt,
            boolean online
    ) {
        this.id = id;
        this.information = information;
        this.apiBaseUrl = apiBaseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.version = version;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.online = online;
    }

    // Mapping methods

    public Game toDomain() {
        return new Game(
                new GameId(this.id),
                this.version,
                this.apiBaseUrl,
                this.healthCheckUrl,
                this.information.toDomain(),
                this.registeredAt,
                this.lastUpdatedAt,
                this.online
        );
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getGameId().value(),
                JpaGameInformationEmbeddable.fromDomain(game.getGameInformation()),
                game.getApiBaseUrl(),
                game.getHealthCheckUrl(),
                game.getVersion(),
                game.getRegisteredAt(),
                game.getLastUpdatedAt(),
                game.isOnline()
        );
    }

}
