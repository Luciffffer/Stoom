package be.kdg.ipj3.tictactoe.backend.web.api.dto;

import java.util.UUID;

public record UserRequestDto(
        UUID userId,
        String username
) {
}

