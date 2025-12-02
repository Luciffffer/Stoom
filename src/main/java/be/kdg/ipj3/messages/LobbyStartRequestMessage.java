package be.kdg.ipj3.messages;

import java.util.List;
import java.util.UUID;

public record LobbyStartRequestMessage(
        UUID lobbyId,
        List<UUID> playersIds,
        boolean isAiGame
) {
}
