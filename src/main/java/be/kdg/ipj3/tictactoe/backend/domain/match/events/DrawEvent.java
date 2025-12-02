package be.kdg.ipj3.tictactoe.backend.domain.match.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

import java.util.ArrayList;
import java.util.List;

public class DrawEvent extends DomainEvent {
    private final MatchId matchId;
    List<SessionId> sessionIds = new ArrayList<>();

    public DrawEvent(MatchId matchId, List<SessionId> sessionIds) {
        this.matchId = matchId;
        this.sessionIds = sessionIds;
    }

    public MatchId getMatchId() { return matchId; }
    public List<SessionId> getSessionIds() { return sessionIds; }
}