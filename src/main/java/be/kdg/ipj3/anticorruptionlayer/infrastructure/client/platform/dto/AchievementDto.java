package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.game.Achievement;

public record AchievementDto(
    String id,
    String name,
    String description,
    String iconUrl
) {
    public static AchievementDto fromDomain(Achievement achievement) {
        return new AchievementDto(
                achievement.code(),
                achievement.name(),
                achievement.description(),
                achievement.iconUrl()
        );
    }
}
