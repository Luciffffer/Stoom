package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;

public record GameDto(
        String gameId,
        int version,
        GameSpecsDto gameSpecs,
        boolean online
) {
    public static GameDto fromDomain(Game game) {
        return new GameDto(
                game.getGameId().value(),
                game.getVersion(),
                GameSpecsDto.fromDomain(game.getGameInformation()),
                game.isOnline()
        );
    }
}
