package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import java.util.List;

public record RegistrationRequest(
        String gameId,
        String baseUrl,
        String healthCheckUrl,
        String frontendPlayMountUrl,
        int version,

        GameSpecsDto gameSpecs,

        List<AchievementDto> achievements,
        List<AiBotDto> supportedAiBots,
        String gameRules
) {
//    public static RegistrationRequest fromDomain(GameRegistration registration) {
//        return new RegistrationRequest(
//                registration.getGameId(),
//                registration.getBaseUrl(),
//                registration.getHealthCheckUrl(),
//                registration.getFrontendPlayMountUrl(),
//                registration.getVersion(),
//                GameSpecsDto.fromDomain(registration.getSpecs()),
//                registration.getAchievements().stream().map(AchievementDto::fromDomain).toList(),
//                registration.getSupportedAiBots().stream().map(AiBotDto::fromDomain).toList(),
//                registration.getGameRules()
//        );
//    }
}