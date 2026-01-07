package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.messages.GameStartedMessage;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;

public interface GameEventPublisher {
    void publishGameStarted(GameStartedMessage message);

    void publishGameFinished(GameFinishedMessage match);

    void publishMatchCreationError(GameMatchCreationErrorMessage message);

    void publishMatchCreated(GameMatchCreatedMessage message);

    void publishAchievementUnlocked(AchievementUnlockedMessage message);
}
