package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.backend.infrastructure.client.RegistrationClient;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.GameSpecsDto;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.RegistrationRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class ServiceRegistration implements CommandLineRunner {

    private final RegistrationClient registrationClient;
    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    private static final String GAME_ID = "tictactoe";

    private static final GameSpecsDto GAME_SPECS = new GameSpecsDto(
            "Tic Tac Toe",
            "Classic Tic Tac Toe game",
            "Stoom",
            "Classic"
    );

    @Value("${service.registration.version}")
    private String version;

    @Value("${service.registration.apiBaseUrl}")
    private String apiBaseUrl;

    @Value("${service.registration.healthCheckUrl}")
    private String healthCheckUrl;

    @Value("${service.registration.required}")
    private boolean registrationRequired;

    public ServiceRegistration(RegistrationClient registrationClient) {
        this.registrationClient = registrationClient;
    }

    @Override
    public void run(String... args) throws Exception {
        registerService();
    }

    private void registerService() {
        if (!registrationRequired) {
            log.info("Service registration is disabled.");
            return;
        }

        try {
            log.info("Starting registration service...");
            var request = new RegistrationRequest(
                    GAME_ID,
                    apiBaseUrl,
                    healthCheckUrl,
                    Integer.parseInt(version),
                    GAME_SPECS
            );
            registrationClient.registerService(request);
        } catch (Exception e) {
            log.error("Error registering service", e);
            throw e;
        }
    }

}
