package be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher;

import be.kdg.ipj3.messages.GameFinishedMessage;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;

public interface GameEventPublisher {
    void publishGameFinished(GameFinishedMessage match);
}
