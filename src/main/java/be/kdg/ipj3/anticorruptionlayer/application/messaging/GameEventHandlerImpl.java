package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.application.GameRegistrationService;
import be.kdg.ipj3.anticorruptionlayer.application.match.MatchService;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameEndedMessage;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.List;

@Component
public class GameEventHandlerImpl implements GameEventHandler {
    private final GameRegistrationService gameRegistrationService;
    private final MatchService matchService;

    public GameEventHandlerImpl(GameRegistrationService gameRegistrationService, MatchService matchService) {
        this.gameRegistrationService = gameRegistrationService;
        this.matchService = matchService;
    }

    @Override
    public void handleGameRegistered(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements) {

        gameRegistrationService.registerGame(
                registrationId,
                timestamp,
                pictureUrl,
                achievements);

    }

    @Override
    public void handleGameCreated(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp) {
        matchService.updateMatch(
                matchId,
                whitePlayerId,
                blackPlayerId,
                timestamp);
        matchService.recordActivity(matchId, whitePlayerId, blackPlayerId, timestamp);
    }

    @Override
    public void handleGameUpdated(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp) {
        matchService.updateMatch(
                matchId,
                whitePlayerId,
                blackPlayerId,
                timestamp);
        matchService.recordActivity(matchId, whitePlayerId, blackPlayerId, timestamp);
    }

    @Override
    public void handleGameMoveMade(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp) {
        matchService.recordActivity(matchId, whitePlayerId, blackPlayerId, timestamp);
    }

    @Override
    public void handleGameEnded(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, GameEndedMessage.EndReason endReason, GameEndedMessage.Winner winner, int totalMoves, String messageType, Timestamp timestamp) {
        matchService.finishMatch(matchId, whitePlayerId, blackPlayerId, endReason, winner, timestamp);
    }

    @Override
    public void handleAchievementAcquired(MatchId matchId, UserId playerId, String playerName, AchievementId achievementId, String achievementDescription, String messageType, Timestamp timestamp) {
        matchService.unlockAchievement(
                matchId,
                playerId,
                achievementId,
                timestamp);
        matchService.recordActivity(matchId, playerId, timestamp);
    }


}