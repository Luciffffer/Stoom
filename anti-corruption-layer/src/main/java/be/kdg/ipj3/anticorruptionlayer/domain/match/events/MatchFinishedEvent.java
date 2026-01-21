package be.kdg.ipj3.anticorruptionlayer.domain.match.events;


import be.kdg.ipj3.anticorruptionlayer.domain.DomainEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchResult;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;

import java.time.Instant;

public final class MatchFinishedEvent extends DomainEvent {

    private final MatchId matchId;
    private final MatchResult result;
    private final Instant startTime;
    private final Instant endTime;
    private final UserId whitePlayerId;
    private final UserId blackPlayerId;

    public MatchFinishedEvent(
            final MatchId matchId,
            final MatchResult result,
            final Instant startTime,
            final Instant endTime,
            final UserId whitePlayerId,
            final UserId blackPlayerId
    ) {
        super();
        this.matchId = matchId;
        this.result = result;
        this.startTime = startTime;
        this.endTime = endTime;
        this.whitePlayerId = whitePlayerId;
        this.blackPlayerId = blackPlayerId;
    }

    public MatchId getMatchId() {
        return matchId;
    }

    public MatchResult getResult() {
        return result;
    }

    public Instant getStartTime() {
        return startTime;
    }

    public Instant getEndTime() {
        return endTime;
    }

    public UserId getWhitePlayerId() {
        return whitePlayerId;
    }

    public UserId getBlackPlayerId() {
        return blackPlayerId;
    }

}
