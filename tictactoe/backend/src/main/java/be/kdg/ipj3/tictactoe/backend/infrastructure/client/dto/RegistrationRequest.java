package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

import java.util.List;

public record RegistrationRequest(
        String gameId,
        String baseUrl,
        String healthCheckUrl,
        int version,
        GameSpecsDto gameSpecs,
        List<AchievementDto> achievements,
        List<AiBotDto> supportedAiBots,
        String frontendPlayMountUrl,
        String gameRules
) { }
