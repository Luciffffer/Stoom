package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameEndedMessage;

import java.sql.Timestamp;
import java.util.List;

public interface GameEventHandler {
    void handleGameRegistered(GameRegistrationId registrationId, Timestamp timestamp, String pictureUrl, List<Achievement> achievements);

    void handleAchievementAcquired(MatchId matchId, UserId playerId, String playerName, AchievementId achievementId, String achievementDescription, String messageType, Timestamp timestamp);

    void handleGameCreated(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp);

    void handleGameUpdated(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp);

    void handleGameMoveMade(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, Timestamp timestamp);

    void handleGameEnded(MatchId matchId, UserId whitePlayerId, UserId blackPlayerId, GameEndedMessage.EndReason endReason, GameEndedMessage.Winner winner, int totalMoves, String messageType, Timestamp timestamp);
}