package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.PlayerId;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record LobbyDto(UUID lobbyId, String gameId, LobbyType type, int maxPlayers, LobbyStatus status,
                       String inviteCode, List<UUID> playerIds
) {
    public static LobbyDto from(final Lobby lobby) {
        return new LobbyDto(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getType(),
                lobby.getMaxPlayers(),
                lobby.getStatus(),
                lobby.getInviteCode(),
                lobby.getPlayers()
                        .stream()
                        .map(PlayerId::id)
                        .collect(Collectors.toList())
        );
    }
}