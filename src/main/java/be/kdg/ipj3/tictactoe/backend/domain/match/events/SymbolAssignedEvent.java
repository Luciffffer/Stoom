package be.kdg.ipj3.tictactoe.backend.domain.match.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

public class SymbolAssignedEvent extends DomainEvent {
    private final SessionId sessionId;
    private final Symbol assignedSymbol;

    public SymbolAssignedEvent( SessionId sessionId, Symbol assignedSymbol) {
        this.assignedSymbol = assignedSymbol;
        this.sessionId = sessionId;
    }

    public Symbol getAssignedSymbol() {
        return assignedSymbol;
    }

    public SessionId getSessionId() {
        return sessionId;
    }
}
