package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record AiBot(
        AiBotId id,
        String difficultyLevel,
        String iconPath,
        int order) {
    public AiBot {
        if (difficultyLevel == null || difficultyLevel.isBlank()) {
            throw new IllegalArgumentException("AI Bot difficulty level cannot be null or blank");
        }
        if (iconPath == null || iconPath.isBlank()) {
            throw new IllegalArgumentException("AI Bot icon path cannot be null or blank");
        }
        if (order < 0) {
            throw new IllegalArgumentException("AI Bot order must be non-negative");
        }
    }
}
