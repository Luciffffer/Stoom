package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import java.util.List;

public record RegistrationRequestDto(
        String gameId,
        String baseUrl,
        String healthCheckUrl,
        String frontendPlayMountUrl,
        int version,
        MultiplayerType multiplayerType,
        GameSpecsDto gameSpecs,
        List<AchievementDto> achievements,
        List<AiBotDto> supportedAiBots,
        String gameRules
) {
    public enum MultiplayerType {
        ONLINE,
        LOCAL
    }
}