package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.game.Game;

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
    public static RegistrationRequest fromDomain(Game game) {
        return new RegistrationRequest(
                game.getGameId(),
                game.getBaseUrl(),
                game.getHealthCheckUrl(),
                game.getFrontendPlayMountUrl(),
                game.getVersion(),
                GameSpecsDto.fromDomain(game.getSpecs()),
                game.getAchievements().stream().map(AchievementDto::fromDomain).toList(),
                game.getSupportedAiBots().stream().map(AiBotDto::fromDomain).toList(),
                game.getGameRules()
        );
    }
}
