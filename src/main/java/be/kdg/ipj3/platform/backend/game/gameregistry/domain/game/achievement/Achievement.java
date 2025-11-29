package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement;

public record Achievement(

        AchievementId id,
        String name,
        String description,
        String iconPath
) {
    public Achievement {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Achievement name cannot be null or blank");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Achievement description cannot be null or blank");
        }
        if (iconPath == null || iconPath.isBlank()) {
            throw new IllegalArgumentException("Achievement icon path cannot be null or blank");
        }
    }
}
