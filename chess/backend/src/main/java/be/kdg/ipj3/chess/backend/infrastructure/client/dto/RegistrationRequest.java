package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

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

        String gameRules,
        boolean supportsPlayerStats,
        boolean supportsMatchReviews
) { }
