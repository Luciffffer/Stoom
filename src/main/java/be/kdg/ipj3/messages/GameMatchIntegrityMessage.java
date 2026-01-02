package be.kdg.ipj3.messages;

import java.util.UUID;

public record GameMatchIntegrityMessage(
        UUID matchId,
        boolean hasIntegrityIssue,
        String integrityIssue
) {
}
