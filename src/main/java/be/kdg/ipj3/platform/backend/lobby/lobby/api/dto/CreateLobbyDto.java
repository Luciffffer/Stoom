package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateLobbyDto(
        @NotBlank(message = "Game is required")
        String gameId,
        @NotNull(message = "Lobby type is required")
        LobbyType type
) {
}