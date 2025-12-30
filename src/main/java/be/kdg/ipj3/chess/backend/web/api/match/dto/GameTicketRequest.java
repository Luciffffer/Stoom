package be.kdg.ipj3.chess.backend.web.api.match.dto;

import java.util.UUID;

public record GameTicketRequest(
        UUID userId
) {
}
