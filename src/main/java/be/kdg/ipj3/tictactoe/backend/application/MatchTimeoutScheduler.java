package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.transaction.Transactional;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchTimeoutScheduler {

    private final MatchRepository matchRepository;
    private final ApplicationEventPublisher publisher;

    public MatchTimeoutScheduler(MatchRepository matchRepository,
                                 ApplicationEventPublisher publisher) {
        this.matchRepository = matchRepository;
        this.publisher = publisher;
    }

    @Scheduled(fixedRate = 1000)
    @Transactional
    public void checkTurnTimeouts() {

        List<Match> activeMatches = matchRepository.findByIsOverFalse();

        LocalDateTime now = LocalDateTime.now();

        for (Match match : activeMatches) {

            if (match.getTurnEndsAt() != null && match.getTurnEndsAt().isBefore(now)) {

                SessionId expired = match.getCurrentPlayer();

                match.abandonDueToTimeout(expired);

                // publish events
                match.getDomainEvents().forEach(publisher::publishEvent);
                match.clearDomainEvents();

                matchRepository.save(match);
            }
        }
    }
}