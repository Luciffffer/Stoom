package be.kdg.ipj3.chess.backend.api.match.dto;

import java.util.UUID;

public record GameTicketRequest(
        UUID userId
) {
}
