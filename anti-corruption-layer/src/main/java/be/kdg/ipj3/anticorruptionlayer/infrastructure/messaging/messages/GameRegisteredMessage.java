package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public record GameRegisteredMessage(
        UUID registrationId,
        String frontendUrl,
        String pictureUrl,
        List<Achievement> availableAchievements,
        String messageType,
        Timestamp timestamp
) {
    public record Achievement(
            String code,
            String description
    ) {
    }
}