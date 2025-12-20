package be.kdg.ipj3.platform.backend.game.internalapi.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;

import java.time.LocalDateTime;
import java.util.List;

public record GameDto(
        String id,
        int version,
        GameSpecsDto gameSpecs,
        List<AchievementDto> achievements,
        List<AiBotDto> supportedAiBots,
        boolean online,
        LocalDateTime updatedAt,
        String frontendPlayMountUrl,
        boolean isFavourite
) {
    public static GameDto fromDomain(
            Game game,
            boolean isOnline,
            PublicFileManager publicFileManager,
            boolean isFavourite
    ) {
        return new GameDto(
                game.getGameId().value(),
                game.getVersion(),
                GameSpecsDto.fromDomain(game.getGameInformation(), publicFileManager),
                game.getAchievements().stream()
                        .map(achievement -> AchievementDto.fromDomain(achievement, publicFileManager))
                        .toList(),
                game.getSupportedAiBots().stream()
                        .map(aiBot -> AiBotDto.fromDomain(aiBot, publicFileManager))
                        .toList(),
                isOnline,
                game.getLastUpdatedAt(),
                game.getFrontendPlayMountUrl(),
                isFavourite
        );
    }
}
