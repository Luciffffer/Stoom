package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.SymbolAssignedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.events.SessionsCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class SessionService {
    private final SessionRepository sessionRepository;
    private final ApplicationEventPublisher eventPublisher;


    public SessionService(SessionRepository sessionRepository,
                          ApplicationEventPublisher eventPublisher) {
        this.sessionRepository = sessionRepository;
        this.eventPublisher = eventPublisher;
    }


    /**
     * Create sessions for the given users.
     * Publish SessionsCreatedEvent after ALL sessions are created.
     * @param users the users to create sessions for
     * @param isAiGame indicates if the game is against an AI because this influences match creation
     */
    public Map<UserId, SessionId> createSessions(List<User> users, Boolean isAiGame) {

        // Create sessions and collect their IDs
        List<Session> sessions = users.stream()
                .map(userId -> new Session(SessionId.create(), userId.getUserId(), userId.getUsername()))
                .toList();

        // Save all sessions at once
        sessionRepository.saveAll(sessions);

        // Extract the session IDs to include in the event
        List<SessionId> sessionIds = sessions.stream()
                .map(Session::getId)
                .toList();

        // We publish application here and not in the session aggregate because we
        // only need to publish event once to initialize game and not per session created
        // We only handle event if session are persisted successfully
        eventPublisher.publishEvent(
                new SessionsCreatedEvent(sessionIds, isAiGame)
        );

        // Return the created sessions
        return sessions.stream()
                .collect(Collectors.toMap(Session::getUserId, Session::getId));
    }

    public Map<UserId, SessionId> createSessionsWithoutEvent(List<User> users, boolean isAiGame) {
        // Create sessions and collect their IDs
        List<Session> sessions = users.stream()
                .map(userId -> new Session(SessionId.create(), userId.getUserId(), userId.getUsername()))
                .toList();

        // Save all sessions at once
        sessionRepository.saveAll(sessions);

        return sessions.stream()
                .collect(Collectors.toMap(Session::getUserId, Session::getId));
    }

    /**
     * Handle the SymbolAssignedEvent to update the session with the assigned symbol.
     *
     * @param event the SymbolAssignedEvent containing session ID and assigned symbol
     */
    @EventListener
    public void handleSymbolAssigned(SymbolAssignedEvent event) {
        Session session = sessionRepository.findById(event.getSessionId())
                .orElseThrow(() -> new IllegalStateException(
                        "Session not found for symbol assignment: " + event.getSessionId()
                ));

        session.assignSymbol(event.getAssignedSymbol());

        sessionRepository.save(session);
    }


    public Session getSessionById(SessionId sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("No session found for ID: " + sessionId.id()));
    }
}
