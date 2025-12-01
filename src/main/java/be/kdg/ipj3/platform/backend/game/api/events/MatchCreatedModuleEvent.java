package be.kdg.ipj3.platform.backend.game.api.events;

import java.util.List;
import java.util.UUID;

public record MatchCreatedModuleEvent(
        UUID lobbyId,
        List<UserSessionDto> userSessions
) {
    public record UserSessionDto(
            UUID userId,
            UUID sessionId
    ) {}
}
