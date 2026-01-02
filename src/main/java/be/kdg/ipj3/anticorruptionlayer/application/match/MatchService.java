package be.kdg.ipj3.anticorruptionlayer.application.match;

import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.NotFoundException;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

@Service
@Transactional
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private final MatchRepository matches;

    private final DomainEventPublisher domainEventPublisher;

    private final GameEventPublisher publisher;

    @Value("${service.platform.registration.gameId}")
    private String gameId;


    public MatchService(
            final MatchRepository matches, DomainEventPublisher domainEventPublisher, GameEventPublisher publisher
    ) {
        this.matches = matches;
        this.domainEventPublisher = domainEventPublisher;
        this.publisher = publisher;
    }

    public String generateGameTicket(MatchId matchId, UserId userId) {
        log.debug("Generating game ticket for matchId: {} and userId: {}", matchId, userId);

        // Ensure match exists
        Match match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        // Ensure player is part of the match
        if (!match.hasPlayer(userId)) {
            throw new NotFoundException("Player not found in match");
        }

        String gameTicket = matchId.value().toString();
        log.info("Generated game ticket for matchId: {} and userId: {}", matchId, userId);

        // In the external game system, the game ticket is simply the match ID as a string
        return gameTicket;
    }

    public void updateMatch(MatchId matchId, UserId whitePlayer, UserId blackPlayer, Timestamp timestamp) {
        log.debug("Updating match {} with players {} and {}", matchId, whitePlayer, blackPlayer);

        Match match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        match.updatePlayers(whitePlayer, blackPlayer);

        if (match.hasIntegrityViolation()) {
            log.warn("Integrity issue detected in match {}", matchId);
        }

        matches.save(match);
        domainEventPublisher.publishEvents(match);

        log.info("Match {} updated with players {} and {}", matchId, whitePlayer, blackPlayer);
    }

    public void unlockAchievement(MatchId matchId, UserId playerId, AchievementId achievementId, Timestamp timestamp) {
        log.debug("Unlocking achievement {} for player {} in match {}", achievementId, playerId, matchId);

        Match match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        // Ensure player is part of the match

        if (!match.hasPlayer(playerId)) {
            log.warn("Player with id {} not found in match {}", playerId.value(), matchId.value());
            throw new NotFoundException("Player not found in match");
        }

        //ToDO: also domain event?
        //TODO: please turn all of these into domain events later for clean code

        publisher.publishAchievementUnlocked(
                new AchievementUnlockedMessage(
                        achievementId.value(),
                        playerId.value(),
                        this.gameId,
                        timestamp.toLocalDateTime()));

        log.info("Achievement {} unlocked for player {} in match {}", achievementId, playerId, matchId);

    }
}
