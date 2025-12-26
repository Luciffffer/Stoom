package be.kdg.ipj3.anticorruptionlayer.domain.game;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.List;

@AggregateRoot
public class Game {
    @Identity
    private final String gameId;
    private final String baseUrl;
    private final String healthCheckUrl;
    private final String frontendPlayMountUrl;
    private final int version;
    private final GameSpecs specs;
    private final List<Achievement> achievements;
    private final List<AiBot> supportedAiBots;
    private final String gameRules;

    public Game(String gameId, String baseUrl, String healthCheckUrl, String frontendPlayMountUrl, int version, GameSpecs specs, List<Achievement> achievements, List<AiBot> supportedAiBots, String gameRules) {
        this.gameId = gameId;
        this.baseUrl = baseUrl;
        this.healthCheckUrl = healthCheckUrl;
        this.frontendPlayMountUrl = frontendPlayMountUrl;
        this.version = version;
        this.specs = specs;
        this.achievements = achievements;
        this.supportedAiBots = supportedAiBots;
        this.gameRules = gameRules;
    }

    public static Game create(String gameId, String baseUrl, String healthCheckUrl, String frontendUrl, int version, GameSpecs specs, List<Achievement> achievements, String gameRules) {
        return new Game(gameId, baseUrl, healthCheckUrl, frontendUrl, version, specs, achievements, new ArrayList<>(), gameRules);
    }

    // Getters
    public String getGameId() {
        return gameId;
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

    public int getVersion() {
        return version;
    }

    public GameSpecs getSpecs() {
        return specs;
    }

    public List<Achievement> getAchievements() {
        return achievements;
    }

    public List<AiBot> getSupportedAiBots() {
        return supportedAiBots;
    }

    public String getGameRules() {
        return gameRules;
    }
}