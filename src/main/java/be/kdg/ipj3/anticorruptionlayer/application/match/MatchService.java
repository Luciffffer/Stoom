package be.kdg.ipj3.anticorruptionlayer.application.match;

import be.kdg.ipj3.anticorruptionlayer.application.applicationevents.AchievementUnlockedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.NotFoundException;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.*;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameEndedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;

@Service
@Transactional
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private final MatchRepository matchRepository;

    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    public MatchService(
            final MatchRepository matchRepository, final DomainEventPublisher domainEventPublisher, final ApplicationEventPublisher applicationEventPublisher
    ) {
        this.matchRepository = matchRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public String generateGameTicket(MatchId matchId, UserId userId) {
        log.debug("Generating game ticket for matchId: {} and userId: {}", matchId, userId);

        // Ensure match exists
        Match match = matchRepository.findById(matchId)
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

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        match.updatePlayers(whitePlayer, blackPlayer);

        if (match.hasIntegrityViolation()) {
            log.warn("Integrity issue detected in match {}", matchId);
        }

        matchRepository.save(match);
        domainEventPublisher.publishEvents(match);

        log.info("Match {} updated with players {} and {}", matchId, whitePlayer, blackPlayer);
    }

    public void unlockAchievement(MatchId matchId, UserId playerId, AchievementId achievementId, Timestamp timestamp) {
        log.debug("Unlocking achievement {} for player {} in match {}", achievementId, playerId, matchId);

        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        if (match.getStatus() != MatchStatus.IN_PROGRESS) {
            log.warn("Cannot unlock achievement for match {} that is not in progress", matchId.value());
            throw new IllegalStateException("Match is not in progress");
        }
        // Ensure player is part of the match

        if (!match.hasPlayer(playerId)) {
            log.warn("Player with id {} not found in match {}", playerId.value(), matchId.value());
            throw new NotFoundException("Player not found in match");
        }

        //TODO: validate if the achievement exists in the game?

        applicationEventPublisher.publishEvent(new AchievementUnlockedEvent(achievementId, playerId, timestamp));

        log.info("Achievement {} unlocked for player {} in match {}", achievementId, playerId, matchId);

    }

    public void finishMatch(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, GameEndedMessage.EndReason endReason, GameEndedMessage.Winner winner, Timestamp timestamp) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        if (!match.validatePlayers(whitePlayerId, blackPlayerId)) {
            log.warn("Player IDs do not match for match {}", matchId);
            throw new IllegalArgumentException("Player IDs do not match the match record");
        }

        if (winner == GameEndedMessage.Winner.DRAW) {
            match.draw();
        } else {
            UserId winnerId = (winner == GameEndedMessage.Winner.WHITE) ? match.getWhitePlayerId() : match.getBlackPlayerId();
            match.win(winnerId);
        }
        matchRepository.save(match);
        domainEventPublisher.publishEvents(match);

        log.info("Match {} finished with reason {}", matchId, match.getResult().reason());
    }
}

