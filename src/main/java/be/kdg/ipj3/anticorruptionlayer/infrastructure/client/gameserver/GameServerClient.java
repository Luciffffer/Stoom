package be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver;


import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequestResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;

@FeignClient(name = "game-server-client", url = "${service.game-server.url}")
public interface GameServerClient {

    @PostMapping("/api/platform/register/{gameId}")
    ExternalRegistrationRequestResponse registerService(@PathVariable UUID gameId, @RequestBody ExternalRegistrationRequest request);
}
