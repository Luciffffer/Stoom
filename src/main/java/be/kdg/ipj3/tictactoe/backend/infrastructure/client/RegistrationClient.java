package be.kdg.ipj3.tictactoe.backend.infrastructure.client;

import be.kdg.ipj3.tictactoe.backend.infrastructure.config.OAuth2FeignConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "registration-client", url = "${service.registration.url}", configuration = OAuth2FeignConfig.class)
public interface RegistrationClient {

    @PostMapping("/api/games/register")
    void registerService(@RequestBody RegistrationRequest request);

    record RegistrationRequest(String gameId, UUID instanceId) { }

}
