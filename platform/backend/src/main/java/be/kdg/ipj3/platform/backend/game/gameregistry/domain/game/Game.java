package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot.AiBot;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.time.LocalDateTime;
import java.util.*;

@AggregateRoot
public class Game extends be.kdg.ipj3.platform.backend.common.domain.AggregateRoot {

    @Identity
    private final GameId gameId;

    private int version;
    private String baseUrl;
    private String healthCheckUrl;
    private String frontendPlayMountUrl;
    private MultiplayerType multiplayerType;
    private GameInformation gameInformation;
    private List<Achievement> achievements;
    private List<AiBot> supportedAiBots;
    private boolean supportsPlayerStats;
    private boolean supportsMatchReviews;

    private final LocalDateTime registeredAt;
    private LocalDateTime lastUpdatedAt;

    public Game(
            final GameId gameId,
            final int version,
            final String baseUrl,
            final String healthCheckUrl,
            final String frontendPlayMountUrl,
            final MultiplayerType multiplayerType,
            final GameInformation gameInformation,
            final List<Achievement> achievements,
            final List<AiBot> supportedAiBots,
            final boolean supportsPlayerStats,
            final boolean supportsMatchReviews
    ) {
        this.gameId = gameId;
        this.version = version;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.multiplayerType = multiplayerType;
        this.gameInformation = gameInformation;
        this.achievements = new ArrayList<>(achievements);
        this.supportedAiBots = new ArrayList<>(supportedAiBots);
        this.registeredAt = LocalDateTime.now();
        this.lastUpdatedAt = LocalDateTime.now();
        this.supportsPlayerStats = supportsPlayerStats;
        this.supportsMatchReviews = supportsMatchReviews;
    }

    public Game(
            final GameId gameId,
            final int version,
            final String baseUrl,
            final String healthCheckUrl,
            final String frontendPlayMountUrl,
            final MultiplayerType multiplayerType,
            final GameInformation gameInformation,
            final List<Achievement> achievements,
            final List<AiBot> supportedAiBots,
            final LocalDateTime registeredAt,
            final LocalDateTime lastUpdatedAt,
            final boolean supportsPlayerStats,
            final boolean supportsMatchReviews
    ) {
        this.gameId = gameId;
        this.version = version;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.multiplayerType = multiplayerType;
        this.gameInformation = gameInformation;
        this.achievements = new ArrayList<>(achievements);
        this.supportedAiBots = new ArrayList<>(supportedAiBots);
        this.registeredAt = registeredAt;
        this.lastUpdatedAt = lastUpdatedAt;
        this.supportsPlayerStats = supportsPlayerStats;
        this.supportsMatchReviews = supportsMatchReviews;
    }

    // Setters / Updaters

    public void updateToNewVersion(
            final int newVersion,
            final String newBaseUrl,
            final String newHealthCheckUrl,
            final String frontendPlayMountUrl,
            final MultiplayerType multiplayerType,
            final GameInformation newGameInformation,
            final List<Achievement> newAchievements,
            final List<AiBot> newSupportedAiBots,
            final boolean supportsPlayerStats,
            final boolean supportsMatchReviews
    ) {
        if (this.version >= newVersion) {
            return; // No update needed
        }
        this.version = newVersion;
        this.baseUrl = newBaseUrl;
        this.healthCheckUrl = newHealthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.multiplayerType = multiplayerType;
        this.gameInformation = newGameInformation;
        this.achievements = new ArrayList<>(newAchievements);
        this.supportedAiBots = new ArrayList<>(newSupportedAiBots);
        this.lastUpdatedAt = LocalDateTime.now();
        this.supportsPlayerStats = supportsPlayerStats;
        this.supportsMatchReviews = supportsMatchReviews;
    }

    public void updateGameInformation(GameInformation newGameInformation) {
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

    public String getFrontendPlayMountUrl() {
        return frontendPlayMountUrl;
    }

    public MultiplayerType getMultiplayerType() {
        return multiplayerType;
    }

    public GameInformation getGameInformation() {
        return gameInformation;
    }

    public List<Achievement> getAchievements() {
        return Collections.unmodifiableList(achievements);
    }

    public List<AiBot> getSupportedAiBots() {
        return Collections.unmodifiableList(supportedAiBots);
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public LocalDateTime getLastUpdatedAt() {
        return lastUpdatedAt;
    }

    public boolean shouldUpdateVersion(int newVersion) {
        return this.version < newVersion;
    }

    public boolean supportsPlayerStats() {
        return supportsPlayerStats;
    }

    public boolean supportsMatchReviews() {
        return supportsMatchReviews;
    }

}
