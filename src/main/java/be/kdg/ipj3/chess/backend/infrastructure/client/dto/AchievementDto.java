package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.achievement.Achievement;

public record AchievementDto (
    String id,
    String name,
    String description,
    String iconUrl
) {
    public static AchievementDto fromDomain(Achievement achievement, String baseUrl) {
        return new AchievementDto(
                achievement.getId().value(),
                achievement.getName(),
                achievement.getDescription(),
                baseUrl + "/" + achievement.getIconPath()
        );
    }
}
