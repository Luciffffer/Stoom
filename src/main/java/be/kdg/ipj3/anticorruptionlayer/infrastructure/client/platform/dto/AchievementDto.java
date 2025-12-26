package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

public record AchievementDto(
    String id,
    String name,
    String description,
    String iconUrl
) {
//    public static AchievementDto fromDomain(Achievement achievement, String baseUrl) {
//        return new AchievementDto(
//                achievement.getId().value(),
//                achievement.getName(),
//                achievement.getDescription(),
//                baseUrl + "/" + achievement.getIconPath()
//        );
//    }
}
