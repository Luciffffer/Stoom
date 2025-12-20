package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.ImageTransferException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.GameClient;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.net.URI;

@Service
public class GameImageTransferService {
    private static final Logger log = LoggerFactory.getLogger(GameImageTransferService.class);

    private final GameClient gameClient;
    private final PublicFileManager publicFileManager;

    public GameImageTransferService(
            GameClient gameClient,
            PublicFileManager publicFileManager
    ) {
        this.gameClient = gameClient;
        this.publicFileManager = publicFileManager;
    }

    public String downloadAndTransfer(String imageUrl, GameId gameId, ImageType imageType) {
        try {
            byte[] imageBytes = gameClient.downloadImage(URI.create(imageUrl));
            String objectPath = buildObjectPath(gameId, imageType, imageUrl);
            String contentType = determineContentType(imageUrl);

            return publicFileManager.uploadFile(imageBytes, objectPath, contentType);
        } catch (Exception ex) {
            log.error("Failed to download and transfer image from URL: {}", imageUrl, ex);
            throw new ImageTransferException("Image transfer failed for URL: " + imageUrl);
        }
    }

    public void deleteCurrentImages(Game game) {
        try {
            publicFileManager.deleteFile(game.getGameInformation().imageAssets().coverImagePath());
            publicFileManager.deleteFile(game.getGameInformation().imageAssets().bannerImagePath());
            for (String screenshotPath : game.getGameInformation().imageAssets().screenshotPaths()) {
                publicFileManager.deleteFile(screenshotPath);
            }

            for (var achievement : game.getAchievements()) {
                publicFileManager.deleteFile(achievement.iconPath());
            }

            for (var aiBot : game.getSupportedAiBots()) {
                publicFileManager.deleteFile(aiBot.iconPath());
            }
        } catch (Exception ex) {
            log.error("Failed to delete current images for game id: {}", game.getGameId().value(), ex);
            throw new ImageTransferException("Failed to delete current images for game id: " + game.getGameId().value());
        }
    }

    private String buildObjectPath(GameId gameId, ImageType imageType, String url) {
        String extension = extractExtension(url);
        String filename = imageType.name().toLowerCase() + "_" + System.currentTimeMillis() + extension;
        return String.format("games/%s/%s", gameId.value(), filename);
    }

    private String extractExtension(String url) {
        int lastDot = url.lastIndexOf('.');
        int queryStart = url.indexOf('?', lastDot);

        if (lastDot == -1) return ".jpg";

        String extension = queryStart > lastDot
                ? url.substring(lastDot, queryStart)
                : url.substring(lastDot);

        return extension.toLowerCase();
    }

    private String determineContentType(String url) {
        String extension = extractExtension(url);
        return switch (extension) {
            case ".jpg", ".jpeg" -> "image/jpeg";
            case ".png" -> "image/png";
            case ".webp" -> "image/webp";
            default -> "image/jpeg";
        };
    }

    public enum ImageType {
        COVER, BANNER, SCREENSHOT, ACHIEVEMENT_ICON, AI_BOT_ICON
    }
}
