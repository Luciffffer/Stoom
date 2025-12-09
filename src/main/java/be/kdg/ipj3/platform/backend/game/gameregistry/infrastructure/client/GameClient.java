package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client;

import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.GameTicketRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.MatchCreationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.GameTicketDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.UserSessionDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.config.GameClientConfig;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.net.URI;
import java.util.List;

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

    @PostMapping
    List<UserSessionDto> createMatch(
            URI matchMakingUrl,
            @RequestBody MatchCreationRequest request
    );

    @PostMapping
    GameTicketDto getMatchTicket(
            URI matchTicketUrl,
            @RequestBody GameTicketRequest request
    );
}
