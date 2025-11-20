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
    private Double latestVersion;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    protected JpaGameEntity() { } // For JPA

    public JpaGameEntity(
            final String id,
            final JpaGameInformationEmbeddable information,
            final Double latestVersion,
            final LocalDateTime registeredAt,
            final LocalDateTime lastUpdatedAt
    ) {
        this.id = id;
        this.information = information;
        this.latestVersion = latestVersion;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    // Mapping methods

    public Game toDomain() {
        return new Game(
                new GameId(this.id),
                this.information.toDomain(),
                this.latestVersion,
                this.registeredAt,
                this.lastUpdatedAt
        );
    }

    public static JpaGameEntity fromDomain(Game game) {
        return new JpaGameEntity(
                game.getGameId().value(),
                JpaGameInformationEmbeddable.fromDomain(game.getGameInformation()),
                game.getLatestVersion(),
                game.getRegisteredAt(),
                game.getLastUpdatedAt()
        );
    }

}
