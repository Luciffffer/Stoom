package be.kdg.ipj3.messages;

import java.util.List;
import java.util.UUID;

public record GameMatchCreatedMessage(
        String gameId,
        UUID lobbyId,
        UUID matchId,
        List<UserSessionDto> userSessions
) {
    public record UserSessionDto(
        UUID userId,
        UUID sessionId
    ) {}
}
