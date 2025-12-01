package be.kdg.ipj3.platform.backend.game.api.events;

import java.util.UUID;

public record MatchErrorModuleEvent(
        UUID lobbyId,
        String errorMessage
) {
}
