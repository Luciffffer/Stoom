package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionsCreatedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Transactional
public class MatchService {
    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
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

        matchRepository.save(match);
    }
}
