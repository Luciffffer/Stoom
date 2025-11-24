package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

public record RegistrationRequest(
        String gameId,
        String apiBaseUrl,
        String healthCheckUrl,
        int version,
        GameSpecsDto gameSpecs
) { }
