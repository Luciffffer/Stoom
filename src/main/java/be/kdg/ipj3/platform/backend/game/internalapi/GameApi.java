package be.kdg.ipj3.platform.backend.game.internalapi;

import be.kdg.ipj3.platform.backend.game.internalapi.dtos.GameDto;

import java.util.List;

/**
 * Public API for the Game module.
 * Used by other modules (e.g., Lobby) to query game information.
 */
public interface GameApi {
    /**
     * Checks if the given AI type ID is valid for the specified game.
     *
     * @param gameId   The game ID
     * @param aiTypeId The AI type ID to validate
     * @return true if the aiTypeId exists in the game's supportedAiBots, false
     *         otherwise
     */
    boolean isValidAiTypeId(String gameId, String aiTypeId);

    List<GameDto> getGamesByIds(List<GameId> gameIds);

    void updateGameRulesDocumentId(GameId gameId, String documentId);

    GameDto getGameById(GameId gameId);
}
