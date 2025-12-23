package be.kdg.ipj3.platform.backend.game.internalapi.events;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;

/**
 * Application Event. Not a domain event!
 * Emitted from GameRegistryService to notify other modules
 */

public class GameRulesCreatedModuleEvent {
    private final GameId gameId;
    private final String gameRules;
    private final String existingDocumentId;

    public GameRulesCreatedModuleEvent(GameId gameId, String gameRules, String existingDocumentId) {
        this.gameId = gameId;
        this.gameRules = gameRules;
        this.existingDocumentId = existingDocumentId;
    }

    public GameId getGameId() { return gameId; }
    public String getGameRules() { return gameRules; }
    public String getExistingDocumentId() { return existingDocumentId; }
}