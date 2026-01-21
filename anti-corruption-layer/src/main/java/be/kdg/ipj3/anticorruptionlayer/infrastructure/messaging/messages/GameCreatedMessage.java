package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages;

import java.sql.Timestamp;
import java.util.UUID;

public record GameCreatedMessage(
        UUID gameId,
        UUID whitePlayerId,
        UUID blackPlayerId,
        String currentFen,
        String status,
        String messageType,
        Timestamp timestamp
) {
}