package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.AiPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;

import java.util.List;

public class LobbyStartRequestEvent extends DomainEvent {

    private final LobbyId lobbyId;
    private final GameId gameId;
    private final List<PlayerId> playerIds;
    private final List<AiPlayer.AiDifficulty> aiDifficulties;

    public LobbyStartRequestEvent(
            final LobbyId lobbyId,
            final GameId gameId,
            final List<PlayerId> playerIds,
            final List<AiPlayer.AiDifficulty> aiDifficulties
    ) {
        super();
        this.lobbyId = lobbyId;
        this.gameId = gameId;
        this.playerIds = playerIds;
        this.aiDifficulties = aiDifficulties;
    }

    public LobbyId getLobbyId() {
        return lobbyId;
    }

    public GameId getGameId() {
        return gameId;
    }

    public List<PlayerId> getPlayerIds() {
        return playerIds;
    }

    public List<AiPlayer.AiDifficulty> getAiDifficulties() {
        return aiDifficulties;
    }
}
