package be.kdg.ipj3.tictactoe.backend.application.messaging;

import be.kdg.ipj3.messages.LobbyStartRequestMessage;
import be.kdg.ipj3.tictactoe.backend.domain.User;

import java.util.List;
import java.util.UUID;

public interface GameMessageEventHandler {

    void handleLobbyStartRequest(
            UUID lobbyId,
            List<User> users,
            boolean isAiGame
    );

}
