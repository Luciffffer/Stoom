package be.kdg.ipj3.platform.backend.lobby.lobby.application.messaging;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;

public interface LobbyMessageEventHandler {
    void handleMatchCreated(
            LobbyId lobbyId,
            MatchId matchId
    );

    void handleMatchCreationError(
            LobbyId lobbyId,
            String errorMessage
    );

    void handleMatchFinished(
            MatchId lobbyId
    );

    void handleMatchIntegrityIssue(MatchId matchId, boolean hashasIntegrityIssue, String integrityIssue);
}
