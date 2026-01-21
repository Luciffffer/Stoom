package be.kdg.ipj3.chess.backend.domain.match.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchResult;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.user.UserId;

import java.time.Duration;
import java.time.Instant;

public final class MatchFinishedEvent extends DomainEvent {

    private final MatchId matchId;
    private final MatchResult result;
    private final String finalFen;
    private final Instant startTime;
    private final Instant endTime;
    private final PlayerData whitePlayerData;
    private final PlayerData blackPlayerData;
    private final MoveRecord lastMove;

    public MatchFinishedEvent(
            final MatchId matchId,
            final MatchResult result,
            final String finalFen,
            final Instant startTime,
            final Instant endTime,
            final PlayerData whitePlayerData,
            final PlayerData blackPlayerData,
            final MoveRecord lastMove
    ) {
        super();
        this.matchId = matchId;
        this.result = result;
        this.finalFen = finalFen;
        this.startTime = startTime;
        this.endTime = endTime;
        this.whitePlayerData = whitePlayerData;
        this.blackPlayerData = blackPlayerData;
        this.lastMove = lastMove;
    }

    public record PlayerData(
            UserId playerId,
            Duration remainingTime
    ) {}

    public MatchId getMatchId() {
        return matchId;
    }

    public MatchResult getResult() {
        return result;
    }

    public String getFinalFen() {
        return finalFen;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public PlayerData getWhitePlayerData() {
        return whitePlayerData;
    }

    public PlayerData getBlackPlayerData() {
        return blackPlayerData;
    }

    public MoveRecord getLastMove() {
        return lastMove;
    }
}
