package be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;

import java.time.LocalDateTime;

public record GameDto(
        String id,
        int version,
        GameSpecsDto gameSpecs,
        boolean online,
        LocalDateTime updatedAt
) {
    public static GameDto fromDomain(
            Game game,
            PublicFileManager publicFileManager
    ) {
        return new GameDto(
                game.getGameId().value(),
                game.getVersion(),
                GameSpecsDto.fromDomain(game.getGameInformation(), publicFileManager),
                game.isOnline(),
                game.getLastUpdatedAt()
        );
    }
}
