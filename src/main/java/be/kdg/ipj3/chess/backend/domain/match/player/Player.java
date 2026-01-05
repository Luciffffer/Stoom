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
    private Integer startingElo;
    private Integer eloDelta;

    public Player(
            final PlayerType playerType,
            final UserId userId,
            final AiBotId aiBotId,
            final Duration timeRemaining,
            final Integer startingElo,
            final Integer eloDelta
    ) {
        this.playerType = playerType;
        this.UserId = userId;
        this.AiBotId = aiBotId;
        this.timeRemaining = timeRemaining;
        this.startingElo = startingElo;
        this.eloDelta = eloDelta;
    }

    public static Player human(UserId userId) {
        return new Player(PlayerType.HUMAN, userId, null, Duration.ZERO, null, null);
    }

    public static Player aiBot(AiBotId aiBotId) {
        return new Player(PlayerType.AI_BOT, null, aiBotId, null, null, null);
    }

    public Player resetForMatch(Duration initialTime) {
        return new Player(this.playerType, this.UserId, this.AiBotId, initialTime, this.startingElo, this.eloDelta);
    }

    // Setters & Updaters

    public void consumeTime(Duration elapsed) {
        this.timeRemaining = this.timeRemaining.minus(elapsed);
    }

    public void setEloData(int startingElo, int eloDelta) {
        if (this.isAi()) {
            throw new UnsupportedOperationException("AI Bot players do not have Elo data.");
        }

        if (this.startingElo != null || this.eloDelta != null) {
            throw new IllegalStateException("Elo data has already been set for this player.");
        }

        this.startingElo = startingElo;
        this.eloDelta = eloDelta;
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

    public Integer getStartingElo() {
        return startingElo;
    }

    public Integer getEloDelta() {
        return eloDelta;
    }
}
