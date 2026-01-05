package be.kdg.ipj3.chess.backend.domain.match.events;

import be.kdg.ipj3.chess.backend.domain.DomainEvent;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;

public class MatchPlayersEloSetEvent extends DomainEvent {
    private final MatchId matchId;

    public MatchPlayersEloSetEvent(MatchId matchId) {
        super();
        this.matchId = matchId;
    }

    public MatchId getMatchId() {
        return matchId;
    }
}
