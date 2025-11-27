package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import java.util.List;

public record GameInformation(
        String title,
        String description,
        String publisher,
        int playerCount,
        ImageAssets imageAssets
) {
    public record ImageAssets(
            String coverImagePath,
            String bannerImagePath,
            List<String> screenshotPaths
    ) { }
}
