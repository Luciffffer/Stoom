package be.kdg.ipj3.platform.backend.game.api.events;

import be.kdg.ipj3.platform.backend.game.api.GameId;
import org.springframework.modulith.events.Externalized;

@Externalized("game::went-offline")
public record GameWentOfflineModuleEvent(
        GameId gameId
) {
}
