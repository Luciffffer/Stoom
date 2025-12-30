package be.kdg.ipj3.anticorruptionlayer.domain.match.events;


import be.kdg.ipj3.anticorruptionlayer.domain.DomainEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;

public final class MatchStartedEvent extends DomainEvent {

    private final MatchId matchId;

    public MatchStartedEvent(final MatchId matchId) {
        super();
        this.matchId = matchId;
    }

    public MatchId getMatchId() {
        return matchId;
    }

}
