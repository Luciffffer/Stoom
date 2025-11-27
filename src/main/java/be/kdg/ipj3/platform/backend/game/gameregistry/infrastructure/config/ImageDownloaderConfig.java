package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.config;

import feign.Request;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
public class ImageDownloaderConfig {
    @Bean
    public Request.Options options() {
        return new Request.Options(
                500,
                TimeUnit.SECONDS,
                500,
                TimeUnit.SECONDS,
                false
        );
    }
}
