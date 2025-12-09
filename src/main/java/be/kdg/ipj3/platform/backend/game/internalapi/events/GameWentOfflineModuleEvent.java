package be.kdg.ipj3.platform.backend.game.internalapi.events;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import org.springframework.modulith.events.Externalized;

@Externalized("game::went-offline")
public record GameWentOfflineModuleEvent(
        GameId gameId
) {
}
