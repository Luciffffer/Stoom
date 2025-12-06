package be.kdg.ipj3.platform.backend.lobby.lobby.api.dto;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.HumanPlayer;

import java.util.UUID;

public record HumanPlayerDto(
        UUID playerId,
        boolean isReady
) {
    public static HumanPlayerDto fromDomain(HumanPlayer humanPlayer) {
        return new HumanPlayerDto(
                humanPlayer.getPlayerId().id(),
                humanPlayer.getIsReady()
        );
    }
}
