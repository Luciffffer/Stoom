package be.kdg.ipj3.platform.backend.lobby.lobby.application.messaging;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;

import java.util.Map;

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
}
