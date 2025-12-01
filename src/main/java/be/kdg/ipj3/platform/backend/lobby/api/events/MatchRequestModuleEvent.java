package be.kdg.ipj3.platform.backend.lobby.api.events;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.GameStartedEvent;
import org.springframework.modulith.events.Externalized;

import java.util.List;
import java.util.UUID;

@Externalized("lobby::match-requested")
public record MatchRequestModuleEvent(
        UUID lobbyId,
        String gameId,
        List<UUID> playerIds
) {
    public static MatchRequestModuleEvent from(
            GameStartedEvent gameStartedEvent
    ) {
        return new MatchRequestModuleEvent(
                gameStartedEvent.getLobbyId().id(),
                gameStartedEvent.getGameId().id(),
                gameStartedEvent.getPlayerIds().stream().map(PlayerId::id).toList()
        );
    }
}
