package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import be.kdg.ipj3.chess.backend.domain.user.services.EloCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class EloHandler {

    private static final Logger log = LoggerFactory.getLogger(EloHandler.class);

    private final UserRepository users;
    private final MatchRepository matches;
    private final EloCalculator eloCalculator;

    public EloHandler(
            final UserRepository users,
            final MatchRepository matches,
            final EloCalculator eloCalculator
    ) {
        this.users = users;
        this.matches = matches;
        this.eloCalculator = eloCalculator;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchFinished(MatchFinishedEvent event) {
        log.debug("Received MatchFinishedEvent for Elo processing");
        if (event.getWhitePlayerData() == null || event.getBlackPlayerData() == null) {
            return; // Skip
        }

        var whiteUser = users.findById(event.getWhitePlayerData().playerId());
        var blackUser = users.findById(event.getBlackPlayerData().playerId());

        if (whiteUser.isEmpty() || blackUser.isEmpty()) {
            log.warn("One of the users not found for Elo processing");
            return; // Skip
        }

        var whiteMatchesPlayed = matches.countMatchesByUserId(event.getWhitePlayerData().playerId());
        var blackMatchesPlayed = matches.countMatchesByUserId(event.getBlackPlayerData().playerId());

        eloCalculator.updateRatings(
                whiteUser.get(),
                whiteMatchesPlayed,
                blackUser.get(),
                blackMatchesPlayed,
                event.getResult()
        );

        log.debug("Elo updated: White User ID {} New Elo {}, Black User ID {} New Elo {}",
                whiteUser.get().getId(), whiteUser.get().getElo(),
                blackUser.get().getId(), blackUser.get().getElo()
        );

        users.save(whiteUser.get());
        users.save(blackUser.get());
    }

}
