package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

import be.kdg.ipj3.tictactoe.backend.domain.achievement.Achievement;

import java.util.List;

public record RegistrationRequest(
        String gameId,
        String baseUrl,
        String healthCheckUrl,
        int version,
        GameSpecsDto gameSpecs,
        List<Achievement> achievements,
        String frontendPlayMountUrl
) { }
