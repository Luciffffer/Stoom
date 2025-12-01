package be.kdg.ipj3.messages;

import java.util.UUID;

public record GameMatchCreationErrorMessage(
        UUID lobbyId,
        String errorMessage
) {
}
