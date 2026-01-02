package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages;

import java.sql.Timestamp;
import java.util.UUID;

public record AchievementAcquiredMessage(
        UUID gameId,
        UUID playerId,
        String playerName,
        String achievementType,
        String achievementDescription,
        String messageType,
        Timestamp timestamp
) {
}