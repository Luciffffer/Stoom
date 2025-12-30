package be.kdg.ipj3.anticorruptionlayer.application.messaging.dto;

import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;

import java.net.URI;

public record HumanPlayerDto(
        UserId userId,
        String displayName,
        URI profilePictureUrl
) {
}
