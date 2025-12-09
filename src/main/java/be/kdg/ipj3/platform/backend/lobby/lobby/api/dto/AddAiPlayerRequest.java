package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import jakarta.validation.constraints.NotBlank;

public record AddAiPlayerRequest(
        @NotBlank(message = "AI type ID is required") String aiTypeId) {
}
