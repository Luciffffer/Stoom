package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;

import java.util.List;

public class LobbyStartedEvent extends DomainEvent {

    private final LobbyId lobbyId;
    private final GameId gameId;

    public LobbyStartedEvent(
            final LobbyId lobbyId,
            final GameId gameId
    ) {
        super();
        this.lobbyId = lobbyId;
        this.gameId = gameId;
    }

    public LobbyId getLobbyId() {
        return lobbyId;
    }

    public GameId getGameId() {
        return gameId;
    }
}
