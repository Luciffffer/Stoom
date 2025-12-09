package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import java.util.UUID;

public record AiPlayerDto(
        UUID playerId,
        String difficulty
) { }
