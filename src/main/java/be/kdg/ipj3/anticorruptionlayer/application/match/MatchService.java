package be.kdg.ipj3.anticorruptionlayer.application.match;

import be.kdg.ipj3.anticorruptionlayer.application.applicationevents.AchievementUnlockedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.NotFoundException;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.*;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameEndedMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Transactional
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private final MatchRepository matchRepository;
    private final GameRegistrationRepository gameRegistrationRepository;

    private final DomainEventPublisher domainEventPublisher;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${service.match.inactivity-timeout-min:30}")
    private int inactivityTimeoutMin;

    @Value("${service.match.finished-grace-period-sec:30}")
    private int finishedGracePeriodSec;

    public MatchService(
            final MatchRepository matchRepository, final GameRegistrationRepository gameRegistrationRepository, final DomainEventPublisher domainEventPublisher, final ApplicationEventPublisher applicationEventPublisher
    ) {
        this.matchRepository = matchRepository;
        this.gameRegistrationRepository = gameRegistrationRepository;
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

        match.recordActivity(timestamp.toInstant());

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

        if (match.getStatus() == MatchStatus.FINISHED) {
            Instant gracePeriodThreshold = Instant.now().minus(finishedGracePeriodSec, ChronoUnit.SECONDS);
            if (match.getEndedAt().isBefore(gracePeriodThreshold)) {
                log.warn("Cannot unlock achievement for match {} that finished more than {} seconds ago", matchId.value(), finishedGracePeriodSec);
                throw new IllegalStateException("Match finished too long ago");
            }
        } else if (match.getStatus() != MatchStatus.IN_PROGRESS) {
            log.warn("Cannot unlock achievement for match {} that is not in progress or recently finished", matchId.value());
            throw new IllegalStateException("Match is not in progress or recently finished");
        }
        // Ensure player is part of the match

        if (!match.hasPlayer(playerId)) {
            log.warn("Player with id {} not found in match {}", playerId.value(), matchId.value());
            throw new NotFoundException("Player not found in match");
        }

        validateIfAchievementExists(achievementId);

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

    public void recordActivity(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp) {
        log.debug("Recording activity for match {} at {}", matchId, timestamp);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        if (!match.validatePlayers(whitePlayerId, blackPlayerId)) {
            log.error("Rejecting activity recording for match {}: Player ID mismatch. Expected white: {}, black: {}. Received white: {}, black: {}",
                    matchId, match.getWhitePlayerId(), match.getBlackPlayerId(), whitePlayerId, blackPlayerId);
            return;
        }

        match.recordActivity(timestamp.toInstant());
        matchRepository.save(match);
    }

    public void recordActivity(MatchId matchId, UserId playerId, Timestamp timestamp) {
        log.debug("Recording activity for player {} in match {} at {}", playerId, matchId, timestamp);
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        if (!match.hasPlayer(playerId)) {
            log.error("Rejecting activity recording for match {}: Player {} is not part of this match.", matchId, playerId);
            return;
        }

        match.recordActivity(timestamp.toInstant());
        matchRepository.save(match);
    }

    public void processTimeouts() {
        log.debug("Checking for timed out matches (threshold: {} min)", inactivityTimeoutMin);
        java.time.Instant timeoutThreshold = java.time.Instant.now().minus(inactivityTimeoutMin, java.time.temporal.ChronoUnit.MINUTES);

        matchRepository.findAllByStatus(MatchStatus.IN_PROGRESS).stream()
                .filter(match -> match.getLastActivityAt().isBefore(timeoutThreshold))
                .forEach(match -> {
                    log.info("Timing out match {} due to inactivity for {} minutes (last activity: {})",
                            match.getId(), inactivityTimeoutMin, match.getLastActivityAt());
                    match.timeout();
                    matchRepository.save(match);
                    domainEventPublisher.publishEvents(match);
                });
    }

    private void validateIfAchievementExists(AchievementId achievementId) {
        GameRegistration gameRegistration = gameRegistrationRepository.findAll().stream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException("No game registration found"));

        boolean achievementExists = gameRegistration.getAchievements().stream()
                .anyMatch(a -> a.getId().equals(achievementId));

        if (!achievementExists) {
            log.warn("Achievement {} does not exist for game {}", achievementId.value(), gameRegistration.getRegistrationId().value());
            throw new NotFoundException("Achievement not found in game");
        }
    }
}

