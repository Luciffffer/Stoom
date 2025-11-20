package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.backend.infrastructure.client.RegistrationClient;
import feign.FeignException;
import feign.RetryableException;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.oauth2.client.ClientAuthorizationException;
import org.springframework.security.oauth2.core.OAuth2AuthorizationException;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Component
public class ServiceRegistration implements CommandLineRunner {

    private final RegistrationClient registrationClient;
    private final Logger log = LoggerFactory.getLogger(ServiceRegistration.class);

    @Value("${service.registration.game-id}")
    private String gameId;

    @Value("${service.registration.instance-id}")
    private UUID instanceId;

    public ServiceRegistration(RegistrationClient registrationClient) {
        this.registrationClient = registrationClient;
    }

    @Override
    public void run(String... args) throws Exception {
        registerService();
    }

    private void registerService() {
        try {
            log.info("Starting registration service...");
            var request = new RegistrationClient.RegistrationRequest(
                    gameId,
                    instanceId
            );
            registrationClient.registerService(request);
        } catch (Exception e) {
            log.error("Error registering service", e);
            throw e;
        }
    }

}
