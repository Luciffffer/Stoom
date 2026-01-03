package be.kdg.ipj3.platform.backend.game.api.events;

import be.kdg.ipj3.platform.backend.game.api.GameId;

/**
 * Application Event. Not a domain event!
 * Emitted from GameRegistryService to notify other modules
 */

public record GameRulesCreatedModuleEvent(GameId gameId, String gameRules, String existingDocumentId) {
}