package be.kdg.ipj3.anticorruptionlayer.infrastructure.config.commandlinerunners;


import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.GameServerClient;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequest;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.client.gameserver.dto.ExternalRegistrationRequestResponse;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ServiceRegistration implements CommandLineRunner {

    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    private final GameServerClient gameServerClient;

    @Value("${service.platform.registration.required}")
    private boolean registrationRequired;

    @Value("${service.game-server.frontend-url}")
    private String gameFrontendUrl;

    public ServiceRegistration(
            GameServerClient gameServerClient
    ) {
        this.gameServerClient = gameServerClient;
    }

    @Override
    @Retry(name = "gameServerRegistration")
    public void run(String... args) throws Exception {
        if (!registrationRequired) {
            log.info("Service registration is disabled.");
            return;
        }
        registerToGameServer();
    }

    public void registerToGameServer() {
        log.info("Attempting to register with Game Server...");
        // There is no specific API endpoint for receiving the game data, the only way to receive
        // the achievements, game name, .. is to " register a game "
        // So we send a placeholder registration request to trigger the external game to create a
        // GameRegisteredEvent with all the data needed
        //
        // This feels a bit hacky, but it's the only way to get the data from the game server

        ExternalRegistrationRequestResponse registration = gameServerClient.registerService(UUID.randomUUID(), new ExternalRegistrationRequest(gameFrontendUrl + "/" + UUID.randomUUID()));

        if (!registration.status().equals("success")) {
            log.error("Error registering service to game server");
            throw new RuntimeException("Error registering service to game server");
        }
    }
}
