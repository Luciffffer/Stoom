package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.applicationevents.MatchTimeoutDetectedEvent;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.timeout.TimeOut;
import be.kdg.ipj3.chess.backend.domain.timeout.TimeOutScheduler;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
public class TimeOutHandler {

    private final TimeOutScheduler timeOutScheduler;
    private final MatchRepository matches;
    private final DomainEventPublisher domainEventPublisher;

    public TimeOutHandler(
            final TimeOutScheduler timeOutScheduler,
            final MatchRepository matches,
            final DomainEventPublisher domainEventPublisher
    ) {
        this.timeOutScheduler = timeOutScheduler;
        this.matches = matches;
        this.domainEventPublisher = domainEventPublisher;
    }

    // Save timeouts after moves and match starts

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMove(MoveMadeEvent event) {
        scheduleTimeOut(event.getMatchId());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMatchStarted(MatchStartedEvent event) {
        scheduleTimeOut(event.getMatchId());
    }

    private void scheduleTimeOut(MatchId matchId) {
        var matchOpt = matches.findById(matchId);
        if (matchOpt.isEmpty()) return;

        var match = matchOpt.get();
        var nextTimeout = match.calculateNextTimeOut();
        if (nextTimeout != null) {
            timeOutScheduler.schedule(new TimeOut(match.getId(), nextTimeout));
        } else {
            timeOutScheduler.cancel(match.getId());
        }
    }

    // Listen for timeout detected

    @EventListener
    @Transactional
    public void handleTimeOutDetected(MatchTimeoutDetectedEvent event) {
        var match = matches.findById(event.matchId()).orElse(null);

        if (match == null || !match.isOngoing()) {
            return;
        }

        match.handleTimeout();
        matches.save(match);
        timeOutScheduler.cancel(match.getId());
        domainEventPublisher.publishEvents(match);
    }

}
