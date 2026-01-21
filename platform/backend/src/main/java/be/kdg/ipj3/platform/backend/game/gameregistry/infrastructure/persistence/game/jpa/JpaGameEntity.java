package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.api.GameId;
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

    @OneToMany(mappedBy = "game", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<JpaAiBotEntity> aiBots;

    @Column(nullable = false)
    private String baseUrl;

    @Column(nullable = false)
    private String healthCheckUrl;

    @Column(nullable = false)
    private String frontendPlayMountUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MultiplayerType multiplayerType;

    @Column(nullable = false)
    private int version;

    @Column(nullable = false)
    private LocalDateTime registeredAt;

    @Column(nullable = false)
    private LocalDateTime lastUpdatedAt;

    @Column(nullable = false)
    private boolean supportsPlayerStats;

    @Column(nullable = false)
    private boolean supportsMatchReviews;

    protected JpaGameEntity() { } // For JPA

    public JpaGameEntity(
            String id,
            JpaGameInformationEmbeddable information,
            String baseUrl,
            String healthCheckUrl,
            String frontendPlayMountUrl,
            MultiplayerType multiplayerType,
            int version,
            LocalDateTime registeredAt,
            LocalDateTime lastUpdatedAt,
            boolean supportsPlayerStats,
            boolean supportsMatchReviews
    ) {
        this.id = id;
        this.information = information;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.multiplayerType = multiplayerType;
        this.version = version;
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.supportsPlayerStats = supportsPlayerStats;
        this.supportsMatchReviews = supportsMatchReviews;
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

    public void setAiBots(List<JpaAiBotEntity> aiBots) {
        this.aiBots = aiBots;
        aiBots.forEach(aiBot -> aiBot.setGame(this));
    }

    // Mapping methods

    public Game toDomain() {
        return new Game(
                new GameId(this.id),
                this.version,
                this.baseUrl,
                this.healthCheckUrl,
                this.frontendPlayMountUrl,
                this.multiplayerType,
                this.information.toDomain(),
                this.achievements.stream()
                        .map(JpaAchievementEntity::toDomain)
                        .toList(),
                this.aiBots != null ? this.aiBots.stream()
                        .map(JpaAiBotEntity::toDomain)
                        .toList() : List.of(),
                this.registeredAt,
                this.lastUpdatedAt,
                this.supportsPlayerStats,
                this.supportsMatchReviews
        );
    }

    public static JpaGameEntity fromDomain(Game game) {
        var entity = new JpaGameEntity(
                game.getGameId().value(),
                JpaGameInformationEmbeddable.fromDomain(game.getGameInformation()),
                game.getBaseUrl(),
                game.getHealthCheckUrl(),
                game.getFrontendPlayMountUrl(),
                game.getMultiplayerType(),
                game.getVersion(),
                game.getRegisteredAt(),
                game.getLastUpdatedAt(),
                game.supportsPlayerStats(),
                game.supportsMatchReviews()
        );

        var achievementEntities = game.getAchievements().stream()
                .map(JpaAchievementEntity::fromDomain)
                .toList();
        entity.setAchievements(achievementEntities);

        var aiBotEntities = game.getSupportedAiBots().stream()
                .map(JpaAiBotEntity::fromDomain)
                .toList();
        entity.setAiBots(aiBotEntities);

        return entity;
    }

}
