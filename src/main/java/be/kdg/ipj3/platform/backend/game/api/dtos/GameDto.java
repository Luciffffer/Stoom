package be.kdg.ipj3.platform.backend.game.api.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;

import java.time.LocalDateTime;
import java.util.List;

public record GameDto(
        String id,
        int version,
        GameSpecsDto gameSpecs,
        List<AchievementDto> achievements,
        List<AiBotDto> supportedAiBots,
        boolean online,
        MultiplayerType multiplayerType,
        LocalDateTime updatedAt,
        String frontendPlayMountUrl,
        boolean isFavourite,
        boolean supportsPlayerStats,
        boolean supportsMatchReviews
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
                game.getMultiplayerType(),
                game.getLastUpdatedAt(),
                game.getFrontendPlayMountUrl(),
                isFavourite,
                game.supportsPlayerStats(),
                game.supportsMatchReviews()
        );
    }
}
