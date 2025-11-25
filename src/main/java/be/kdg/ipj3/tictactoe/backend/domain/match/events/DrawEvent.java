package be.kdg.ipj3.tictactoe.backend.domain.match.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;

public class DrawEvent extends DomainEvent {
    private final MatchId matchId;

    public DrawEvent(MatchId matchId) { this.matchId = matchId; }
    public MatchId getMatchId() { return matchId; }
}