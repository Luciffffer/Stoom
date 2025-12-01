package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client;

import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.config.GameClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.net.URI;

@FeignClient(
        name = "game-clients",
        url = "http://placeholder.com", // URI parameter will override this
        configuration = GameClientConfig.class
)
public interface GameClient {
    @GetMapping
    byte[] downloadImage(URI imageUrl);

    @GetMapping
    String performHealthCheck(URI healthCheckUrl);
}
