package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform;

import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.platform.dto.RegistrationRequestDto;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.config.OAuth2FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "platform-client", url = "${service.platform.url}", configuration = OAuth2FeignConfig.class)
public interface PlatformClient {

    @PostMapping("/api/games/register")
    void registerService(@RequestBody RegistrationRequestDto request);
}
