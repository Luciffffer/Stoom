package be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.messages.GameStartedMessage;

public interface GameEventPublisher {
    void publishGameStarted(GameStartedMessage message);
    void publishGameFinished(GameFinishedMessage match);
    void publishMatchCreationError(GameMatchCreationErrorMessage message);
    void publishMatchCreated(GameMatchCreatedMessage message);
}
