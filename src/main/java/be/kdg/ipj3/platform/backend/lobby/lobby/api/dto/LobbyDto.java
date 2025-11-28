package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyType;

import java.util.UUID;

public record LobbyDto(UUID lobbyId, String gameId, LobbyType type, int maxPlayers, LobbyStatus status) {
    public static LobbyDto from(final Lobby lobby) {
        return new LobbyDto(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getType(),
                lobby.getMaxPlayers(),
                lobby.getStatus()
        );
    }
}
