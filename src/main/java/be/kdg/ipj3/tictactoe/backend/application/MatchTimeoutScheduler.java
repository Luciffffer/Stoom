package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MatchTimeoutScheduler {

    private static final Logger log = LoggerFactory.getLogger(MatchTimeoutScheduler.class);
    private final MatchRepository matchRepository;
    private final ApplicationEventPublisher publisher;


    public MatchTimeoutScheduler(MatchRepository matchRepository,
                                 ApplicationEventPublisher publisher) {
        this.matchRepository = matchRepository;
        this.publisher = publisher;
    }

    @Transactional
    @Scheduled(fixedRate = 1000)
    public void checkTurnTimeouts() {
//        log.info("Checking for match turn timeouts...");
        List<Match> activeMatches = matchRepository.findByIsOverFalse();
//        log.info("Found {} matches", activeMatches.size());

        LocalDateTime now = LocalDateTime.now();

        for (Match match : activeMatches) {

            if (match.getTurnEndsAt() != null && match.getTurnEndsAt().isBefore(now)) {

                SessionId expired = match.getCurrentPlayer();

                match.abandonDueToTimeout(expired);

                // publish events
                match.getDomainEvents().forEach(publisher::publishEvent);
                match.clearDomainEvents();

                log.info("Match {} has been abandoned by {}", match.getId(), match.getCurrentPlayer());

                matchRepository.save(match);
            }
        }
    }
}