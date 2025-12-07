package be.kdg.ipj3.chess.backend.domain.match.player;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.player.UserId;
import org.jmolecules.ddd.annotation.Entity;

import java.time.Duration;
import java.time.Instant;

@Entity
public class Player {
    private final PlayerType playerType;
    private final UserId UserId;
    private final AiBotId AiBotId;

    private Instant lastMoveAt;
    private Duration timeRemaining;

    private Player(
            final PlayerType playerType,
            final UserId userId,
            final AiBotId aiBotId,
            final Instant lastMoveAt,
            final Duration timeRemaining
    ) {
        this.playerType = playerType;
        this.UserId = userId;
        this.AiBotId = aiBotId;
        this.lastMoveAt = lastMoveAt;
        this.timeRemaining = timeRemaining;
    }

    public static Player human(UserId userId) {
        return new Player(PlayerType.HUMAN, userId, null, null, Match.BLITZ_TIME_CONTROL);
    }

    public static Player aiBot(AiBotId aiBotId) {
        return new Player(PlayerType.AI_BOT, null, aiBotId, null, Duration.ZERO);
    }

    // Setters & Updaters

    public void startTurn(Instant now) {
        this.lastMoveAt = now;
    }

    public void consumeTime(Duration elapsed) {
        this.timeRemaining = this.timeRemaining.minus(elapsed);
    }

    // Getters

    public PlayerType getPlayerType() {
        return playerType;
    }

    public UserId getUserId() {
        return UserId;
    }

    public AiBotId getAiBotId() {
        return AiBotId;
    }

    public Instant getLastMoveAt() {
        return lastMoveAt;
    }

    public Duration getTimeRemaining() {
        return timeRemaining;
    }
}
