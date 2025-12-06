package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import jakarta.validation.constraints.NotNull;

public record AddAiPlayerRequest(
        @NotNull(message = "Difficulty is required") AiPlayer.AiDifficulty difficulty) {
}
