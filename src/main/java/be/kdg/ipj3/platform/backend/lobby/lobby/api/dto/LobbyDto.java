package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public record LobbyDto(
        UUID lobbyId,
        String gameId,
        LobbyType type,
        String errorMessage,
        int maxPlayers,
        LobbyStatus status,
        String inviteCode,
        List<HumanPlayerDto> humanPlayers,
        List<AiPlayerDto> aiPlayers,
        UUID sessionId,
        UUID conversationId
) {
    public static LobbyDto from(final Lobby lobby, PlayerId currentPlayer) {
        var sessionId = lobby.getSessionIdForPlayer(currentPlayer)
                .map(SessionId::value)
                .orElse(null);

        UUID conversationId = (lobby.getConversationId() != null)
                ? lobby.getConversationId().id()
                : null;

        return new LobbyDto(
                lobby.getId().id(),
                lobby.getGameId().id(),
                lobby.getType(),
                lobby.getErrorMessage(),
                lobby.getMaxPlayers(),
                lobby.getStatus(),
                lobby.getInviteCode(),

                lobby.getHumanPlayers()
                        .stream()
                        .map(HumanPlayerDto::fromDomain)
                        .collect(Collectors.toList()),

                lobby.getAiPlayers()
                        .stream()
                        .map(ai -> new AiPlayerDto(
                                ai.playerId().id(),
                                ai.difficulty().name()
                        ))
                        .collect(Collectors.toList()),
                sessionId,
                conversationId
        );
    }
}