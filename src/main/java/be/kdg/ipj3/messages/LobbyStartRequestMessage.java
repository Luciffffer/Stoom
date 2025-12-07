package be.kdg.ipj3.messages;

import java.util.List;
import java.util.UUID;

public record LobbyStartRequestMessage(
        UUID lobbyId,
        List<PlayerDto> players,
        boolean isAiGame,
        String aiDifficulty
) {
    public record PlayerDto(
            UUID playerId,
            String username
    ) { }
}
