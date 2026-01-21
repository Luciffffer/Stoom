package be.kdg.ipj3.chess.backend.application.messaging;

import be.kdg.ipj3.chess.backend.application.messaging.dto.HumanPlayerDto;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.lobby.LobbyId;

import java.util.List;

public interface GameQueueMessageEventHandler {

    void handleLobbyStartRequest(
            LobbyId lobbyId,
            List<HumanPlayerDto> users,
            List<AiBotId> aiBotIds
    );

}
