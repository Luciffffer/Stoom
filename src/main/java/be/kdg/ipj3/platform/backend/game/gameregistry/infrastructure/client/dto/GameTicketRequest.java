package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto;

import java.util.UUID;

public record GameTicketRequest(
        UUID userId
) {
}
