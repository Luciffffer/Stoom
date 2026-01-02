package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;

public interface GameEventPublisher {
    void publishMatchCreated(GameMatchCreatedMessage message);

    void publishMatchCreationError(GameMatchCreationErrorMessage message);

    void publishAchievementUnlocked(AchievementUnlockedMessage message);
}
