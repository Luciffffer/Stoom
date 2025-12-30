package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.domain.lobby.LobbyId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;


import java.util.List;

public interface GameQueueMessageEventHandler {

    void handleLobbyStartRequest(
            LobbyId lobbyId,
            List<UserId> users);

}
