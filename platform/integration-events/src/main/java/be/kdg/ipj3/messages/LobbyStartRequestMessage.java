package be.kdg.ipj3.messages;

import java.util.List;
import java.util.UUID;

public record LobbyStartRequestMessage(
        UUID lobbyId,
        List<PlayerDto> players,
        List<String> aiPlayers
) {
    public record PlayerDto(
            UUID playerId,
            String username,
            String profilePictureUrl
    ) { }
}
