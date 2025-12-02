package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "games")
public class JpaGameEntity {

    @Id
    private String id;

    @Embedded
    private JpaGameInformationEmbeddable information;


    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<JpaAchievementEntity> achievements;

    @Column(nullable = false)
    private String baseUrl;

    @Column(nullable = false)
    private String healthCheckUrl;

    @Column(nullable = false)
    private String frontendPlayMountUrl;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    protected JpaGameEntity() { } // For JPA

    public JpaGameEntity(
            String id,
            JpaGameInformationEmbeddable information,
            String baseUrl,
            String healthCheckUrl,
            String frontendPlayMountUrl,
            int version,
            LocalDateTime registeredAt,
            LocalDateTime lastUpdatedAt
    ) {
        this.id = id;
        this.information = information;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.version = version;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
    }

    // Getters

    public String getId() {
        return id;
    }

    // Setters

    public void setAchievements(List<JpaAchievementEntity> achievements) {
        this.achievements = achievements;
        achievements.forEach(achievement -> achievement.setGame(this));
    }

    // Mapping methods

    public Game toDomain() {
        return new Game(
                new GameId(this.id),
                this.version,
                this.baseUrl,
                this.healthCheckUrl,
                this.frontendPlayMountUrl,
                this.information.toDomain(),
                this.achievements.stream()
                        .map(JpaAchievementEntity::toDomain)
                        .toList(),
                this.registeredAt,
                this.lastUpdatedAt
        );
    }

    public static JpaGameEntity fromDomain(Game game) {
        var entity = new JpaGameEntity(
                game.getGameId().value(),
                JpaGameInformationEmbeddable.fromDomain(game.getGameInformation()),
                game.getBaseUrl(),
                game.getHealthCheckUrl(),
                game.getFrontendPlayMountUrl(),
                game.getVersion(),
                game.getRegisteredAt(),
                game.getLastUpdatedAt()
        );

        var achievementEntities = game.getAchievements().stream()
                .map(JpaAchievementEntity::fromDomain)
                .toList();

        entity.setAchievements(achievementEntities);
        return entity;
    }

}
