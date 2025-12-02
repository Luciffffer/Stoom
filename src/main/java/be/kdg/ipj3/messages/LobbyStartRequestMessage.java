package be.kdg.ipj3.messages;

import java.util.List;
import java.util.UUID;

public record LobbyStartRequestMessage(
        UUID lobbyId,
        List<UserDto> playersIds,
        boolean isAiGame
) {
    public record UserDto(
            UUID userId,
            String username
    ) { }
}
