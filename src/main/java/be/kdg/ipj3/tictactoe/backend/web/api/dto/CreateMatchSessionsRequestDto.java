package be.kdg.ipj3.tictactoe.backend.web.api.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

public record CreateMatchSessionsRequestDto(
        boolean isAiGame,
        @NotNull List<UserRequestDto> users
) {
}

