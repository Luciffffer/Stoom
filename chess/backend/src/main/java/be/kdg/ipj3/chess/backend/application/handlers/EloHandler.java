package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.applicationevents.MatchPlayersEloCalculatedEvent;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import be.kdg.ipj3.chess.backend.domain.user.services.EloCalculator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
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
    private final ApplicationEventPublisher applicationEventPublisher;
    private final DomainEventPublisher domainEventPublisher;

    public EloHandler(
            final UserRepository users,
            final MatchRepository matches,
            final EloCalculator eloCalculator,
            final ApplicationEventPublisher applicationEventPublisher,
            final DomainEventPublisher domainEventPublisher
    ) {
        this.users = users;
        this.matches = matches;
        this.eloCalculator = eloCalculator;
        this.applicationEventPublisher = applicationEventPublisher;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchFinished(MatchFinishedEvent event) {
        log.debug("Received MatchFinishedEvent for Elo processing");
        if (event.getWhitePlayerData() == null || event.getBlackPlayerData() == null) {
            return; // Skip
        }

        var whiteUserOpt = users.findById(event.getWhitePlayerData().playerId());
        var blackUserOpt = users.findById(event.getBlackPlayerData().playerId());

        if (whiteUserOpt.isEmpty() || blackUserOpt.isEmpty()) {
            log.warn("One of the users not found for Elo processing");
            return; // Skip
        }

        var whiteUser = whiteUserOpt.get();
        var blackUser = blackUserOpt.get();

        var oldWhiteElo = whiteUser.getElo();
        var oldBlackElo = blackUser.getElo();

        var whiteMatchesPlayed = matches.countMatchesByUserId(event.getWhitePlayerData().playerId());
        var blackMatchesPlayed = matches.countMatchesByUserId(event.getBlackPlayerData().playerId());

        var eloUpdates = eloCalculator.updateRatings(
                whiteUser,
                whiteMatchesPlayed,
                blackUser,
                blackMatchesPlayed,
                event.getResult()
        );

        whiteUser.applyNewElo(eloUpdates.newWhiteRating());
        blackUser.applyNewElo(eloUpdates.newBlackRating());

        log.debug("Elo updated: White User ID {} New Elo {}, Black User ID {} New Elo {}",
                whiteUser.getId(), whiteUser.getElo(),
                blackUser.getId(), blackUser.getElo()
        );

        users.save(whiteUser);
        users.save(blackUser);

        // Elo updated for user aggregates, now publish application event for match aggregate update
        applicationEventPublisher.publishEvent(new MatchPlayersEloCalculatedEvent(
                event.getMatchId(),
                oldWhiteElo,
                whiteUser.getElo() - oldWhiteElo,
                oldBlackElo,
                blackUser.getElo() - oldBlackElo
        ));
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchPlayersEloCalculated(MatchPlayersEloCalculatedEvent event) {
        log.debug("Processed MatchPlayersEloCalculatedEvent for Match ID {}", event.matchId().value());

        var match = matches.findById(event.matchId())
                .orElseThrow(() -> new IllegalStateException("Match not found for Elo update"));

        match.setPlayerEloData(
                event.whitePlayerStartingElo(),
                event.whitePlayerEloDelta(),
                event.blackPlayerStartingElo(),
                event.blackPlayerEloDelta()
        );

        matches.save(match);

        // Match aggregate updated, publish domain events for notifier or other handlers
        domainEventPublisher.publishEvents(match);
    }

}
