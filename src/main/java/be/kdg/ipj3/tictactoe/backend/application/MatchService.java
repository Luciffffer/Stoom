package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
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
    private final ApplicationEventPublisher publisher;

    public MatchService(MatchRepository matchRepository, ApplicationEventPublisher publisher) {
        this.matchRepository = matchRepository;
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


    public Match getMatchOfSession(SessionId sessionId) {
        return matchRepository.findBySessionId(sessionId)
                .orElseThrow(() -> new IllegalArgumentException("No match found for session ID: " + sessionId.id()));
    }
}
