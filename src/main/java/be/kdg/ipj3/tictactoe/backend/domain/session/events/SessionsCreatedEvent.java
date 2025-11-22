package be.kdg.ipj3.tictactoe.backend.domain.session.events;

import be.kdg.ipj3.tictactoe.backend.domain.common.DomainEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;

import java.util.List;

/**
 * Event fired when ALL the sessions are created.
 */
public class SessionsCreatedEvent extends DomainEvent {
    private final List<SessionId> sessionIds;
    private final Boolean isAiMatch;

    public SessionsCreatedEvent(List<SessionId> sessionIds, Boolean isAiMatch) {
        this.sessionIds = sessionIds;
        this.isAiMatch = isAiMatch;
    }

    public List<SessionId> getSessionIds() {
        return sessionIds;
    }

    public Boolean getAiMatch() {
        return isAiMatch;
    }
}
