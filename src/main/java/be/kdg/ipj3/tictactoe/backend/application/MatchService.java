package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.events.SessionsCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Transactional
public class MatchService {
    private final MatchRepository matchRepository;
    private final SessionRepository sessionRepository;
    private final ApplicationEventPublisher publisher;

    public MatchService(MatchRepository matchRepository, SessionRepository sessionRepository, ApplicationEventPublisher publisher) {
        this.matchRepository = matchRepository;
        this.sessionRepository = sessionRepository;
        this.publisher = publisher;
    }
    /**
     * When all sessions are created for a match, we need to start the match.
     * The {@link TransactionalEventListener} with {@link TransactionPhase#AFTER_COMMIT} ensures
     * this runs only after the session creation transaction has finished successfully.*
     * @param event the SessionsCreatedEvent containing session IDs and match type
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW) // independent transaction
    public void handleSessionsCreated(SessionsCreatedEvent event) {
        // Initialize match new match
        MatchType matchType = event.getAiMatch() ? MatchType.AI : MatchType.PVP;
        Match match = new Match();
        match.startGame(event.getSessionIds(), matchType);

        // Publish all domain events generated during match start
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        matchRepository.save(match);
    }

    public void playMove(MatchId matchId, SessionId sessionId, int row, int col) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        Session session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found: " + sessionId));

        if (session.getSymbol() == null) {
            throw new IllegalStateException("Session has no symbol assigned: " + sessionId);
        }

        // HUMAN MOVE
        match.makeMove(sessionId, session.getSymbol(), row, col);

        // publish domain events produced by match
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        matchRepository.save(match);

        // --- AI TURN HANDLING ---
        if (match.getMatchType() == MatchType.AI
                && match.getCurrentPlayer() == null
                && !match.getIsOver()) {

            // in volgende user story implementeren we deze call echt
            playAiMove(match);

        }
    }

    @Transactional
    public void resign(MatchId matchId, SessionId sessionId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        // Perform resign
        match.resign(sessionId);

        // publish events
        match.getDomainEvents().forEach(publisher::publishEvent);
        match.clearDomainEvents();

        // persist
        matchRepository.save(match);
    }

    private void playAiMove(Match match) {
        // TODO: implement AI client call in next user story

        throw new UnsupportedOperationException("AI move not yet implemented");
    }

    public Match getMatchOfSession(SessionId sessionId) {
        return matchRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("No match found for session ID: " + sessionId.id()));
    }
}
