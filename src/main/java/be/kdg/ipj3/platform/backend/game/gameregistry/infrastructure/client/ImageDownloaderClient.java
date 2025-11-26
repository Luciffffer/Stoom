package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client;

import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.config.ImageDownloaderConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.net.URI;

@FeignClient(
        name = "image-downloader",
        url = "http://placeholder.com", // URI parameter will override this
        configuration = ImageDownloaderConfig.class
)
public interface ImageDownloaderClient {
    @GetMapping
    byte[] downloadImage(URI imageUrl);
}
