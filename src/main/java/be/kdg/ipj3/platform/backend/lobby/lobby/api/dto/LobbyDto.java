package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public record LobbyDto(
        UUID lobbyId,
        UUID matchId,
        String gameId,
        LobbyType type,
        String errorMessage,
        int maxPlayers,
        LobbyStatus status,
        String inviteCode,
        List<EnrichedHumanPlayerDto> humanPlayers,
        List<AiPlayerDto> aiPlayers,
        boolean matchIntegrityViolation,
        String matchIntegrityViolationMessage,
        UUID conversationId,
        LocalDateTime lastUpdatedAt
) {

    public static LobbyDto fromLobbyEnrichedWithPlayerProjections(
            Lobby lobby,
            List<PlayerProjection> playerProjections,
            UserCosmeticApi userCosmeticApi) {

        var matchId = lobby.getMatchId() != null ? lobby.getMatchId().value() : null;

        UUID conversationId = (lobby.getConversationId() != null)
                ? lobby.getConversationId().id()
                : null;

        // Map projections by playerId for quick lookup
        Map<UUID, PlayerProjection> projectionMap = playerProjections.stream()
                .collect(Collectors.toMap(
                        p -> p.getPlayerProjectionId().id(),
                        p -> p
                ));

        // Enrich human players with projection data and avatar frames
        List<EnrichedHumanPlayerDto> enrichedPlayers = lobby.getHumanPlayers().stream()
                .map(player -> {
                    PlayerProjection projection = projectionMap.get(player.getPlayerId().id());

                    if (projection != null) {
                        // Fetch the active avatar frame for this player
                        String avatarFrameUrl = userCosmeticApi
                                .getActiveUserCosmeticOfType(new UserId(player.getPlayerId().id()), CosmeticTypeDto.AVATAR_FRAME)
                                .map(CosmeticDto::imageUrl)
                                .orElse(null);

                        return EnrichedHumanPlayerDto.from(player, projection, avatarFrameUrl);
                    } else {
                        return EnrichedHumanPlayerDto.fromWithoutProjection(player);
                    }
                })
                .toList();

        return new LobbyDto(
                lobby.getId().id(),
                matchId,
                lobby.getGameId().value(),
                lobby.getType(),
                lobby.getErrorMessage(),
                lobby.getMaxPlayers(),
                lobby.getStatus(),
                lobby.getInviteCode(),
                enrichedPlayers,
                lobby.getAiPlayers()
                        .stream()
                        .map(ai -> new AiPlayerDto(
                                ai.playerId().id(),
                                ai.aiTypeId()
                        ))
                        .collect(Collectors.toList()),
                lobby.isMatchIntegrityViolation(),
                lobby.getMatchIntegrityViolationMessage(),
                conversationId,
                lobby.getLastUpdatedAt()
        );
    }
}