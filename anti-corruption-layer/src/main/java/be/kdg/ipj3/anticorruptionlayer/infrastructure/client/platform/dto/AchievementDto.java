package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;

public record AchievementDto(
    String id,
    String name,
    String description,
    String iconUrl
) {
    public static AchievementDto fromDomain(Achievement achievement) {
        return new AchievementDto(
                achievement.getId().value(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconPath()
        );
    }
}
