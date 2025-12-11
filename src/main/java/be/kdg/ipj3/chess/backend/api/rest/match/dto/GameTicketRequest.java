package be.kdg.ipj3.chess.backend.api.rest.match.dto;

import java.util.UUID;

public record GameTicketRequest(
        UUID userId
) {
}
