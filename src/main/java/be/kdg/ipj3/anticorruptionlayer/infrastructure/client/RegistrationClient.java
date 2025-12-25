package be.kdg.ipj3.anticorruptionlayer.infrastructure.client;


import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.dto.RegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.config.OAuth2FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "registration-client", url = "${service.registration.url}", configuration = OAuth2FeignConfig.class)
public interface RegistrationClient {

    @PostMapping("/api/games/register")
    void registerService(@RequestBody RegistrationRequest request);
}
