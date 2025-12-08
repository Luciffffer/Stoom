package be.kdg.ipj3.chess.backend.application.messaging.dto;

import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.net.URI;

public record HumanPlayerDto(
        UserId userId,
        String displayName,
        URI profilePictureUrl
) {
}
