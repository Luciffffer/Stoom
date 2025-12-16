package be.kdg.ipj3.chess.backend.domain.match.player;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.jmolecules.ddd.annotation.Entity;

import java.time.Duration;

@Entity
public class Player {
    private final PlayerType playerType;
    private final UserId UserId;
    private final AiBotId AiBotId;

    private Duration timeRemaining;

    public Player(
            final PlayerType playerType,
            final UserId userId,
            final AiBotId aiBotId,
            final Duration timeRemaining
    ) {
        this.playerType = playerType;
        this.UserId = userId;
        this.AiBotId = aiBotId;
        this.timeRemaining = timeRemaining;
    }

    public static Player human(UserId userId) {
        return new Player(PlayerType.HUMAN, userId, null, Duration.ZERO);
    }

    public static Player aiBot(AiBotId aiBotId) {
        return new Player(PlayerType.AI_BOT, null, aiBotId, null);
    }

    public Player resetForMatch(Duration initialTime) {
        return new Player(this.playerType, this.UserId, this.AiBotId, initialTime);
    }

    // Setters & Updaters

    public void consumeTime(Duration elapsed) {
        this.timeRemaining = this.timeRemaining.minus(elapsed);
    }

    // Getters

    public PlayerType getPlayerType() {
        return playerType;
    }

    public UserId getUserId() {
        if (playerType == PlayerType.AI_BOT) {
            throw new UnsupportedOperationException("AI Bot players do not have a User ID.");
        }
        return UserId;
    }

    public AiBotId getAiBotId() {
        if (playerType == PlayerType.HUMAN) {
            throw new UnsupportedOperationException("Human players do not have an AI Bot ID.");
        }
        return AiBotId;
    }

    public Duration getTimeRemaining() {
        if (playerType == PlayerType.AI_BOT) {
            throw new UnsupportedOperationException("AI Bot players do not have a time remaining.");
        }
        return timeRemaining;
    }

    public boolean hasRunOutOfTime() {
        if (playerType == PlayerType.AI_BOT) {
            throw new UnsupportedOperationException("AI Bot players do not have a time remaining.");
        }
        return timeRemaining.isNegative() || timeRemaining.isZero();
    }

    public boolean isHuman() {
        return this.playerType == PlayerType.HUMAN;
    }

    public boolean isAi() {
        return this.playerType == PlayerType.AI_BOT;
    }
}
