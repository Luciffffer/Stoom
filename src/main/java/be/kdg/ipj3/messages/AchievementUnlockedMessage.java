package be.kdg.ipj3.messages;

import java.time.LocalDateTime;
import java.util.UUID;

public record AchievementUnlockedMessage(
        String achievementId,
        UUID userId,
        String gameId,
        LocalDateTime unlockedAt

) {}