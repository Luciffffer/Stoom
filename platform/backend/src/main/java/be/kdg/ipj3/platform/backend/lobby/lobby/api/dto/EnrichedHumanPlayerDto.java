package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.playerprojection.PlayerProjection;

import java.util.UUID;

public record EnrichedHumanPlayerDto(
        
        UUID playerId,
        boolean isReady,
        String username,
        String avatarUrl,
        String avatarFrameUrl
) {
    public static EnrichedHumanPlayerDto from(HumanPlayer humanPlayer, PlayerProjection projection, String avatarFrameUrl) {
        return new EnrichedHumanPlayerDto(
                humanPlayer.getPlayerId().id(),
                humanPlayer.getIsReady(),
                projection.getUsername(),
                projection.getAvatarUrl(),
                avatarFrameUrl
        );
    }

    public static EnrichedHumanPlayerDto fromWithoutProjection(HumanPlayer humanPlayer) {
        return new EnrichedHumanPlayerDto(
                humanPlayer.getPlayerId().id(),
                humanPlayer.getIsReady(),
                "Unknown",
                null,
                null
        );
    }
}