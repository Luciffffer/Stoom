package be.kdg.ipj3.chess.backend.infrastructure.config.commandlinerunners;

import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

// Rerun comment

@SpringBootTest
@ActiveProfiles("test")
@EnableWireMock
@TestPropertySource(properties = {
        "service.registration.required=false",
        "service.registration.version=1",
        "service.registration.baseUrl=http://localhost:8081",
        "service.registration.healthCheckUrl=http://localhost:8081/health",
        "service.registration.url=http://localhost:${wiremock.server.port}",
        "service.registration.frontendMountUrl=http://localhost:5174/play/chess/match"
})
class ServiceRegistrationTest {

    @Autowired
    private ServiceRegistration serviceRegistration;

    @Test
    void shouldRegisterSuccessfully_WhenPlatformIsUp() {
        // Arrange
        WireMock.stubFor(WireMock.post(WireMock.urlEqualTo("/api/games/register"))
                .willReturn(WireMock.aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")));

        // Act: invoke the service registration
        assertDoesNotThrow(() -> serviceRegistration.registerService());

        // Assert: verify that the registration request was made with correct details
        WireMock.verify(WireMock.postRequestedFor(WireMock.urlEqualTo("/api/games/register"))
                .withRequestBody(WireMock.matchingJsonPath("$.version", WireMock.equalTo("1")))
                .withRequestBody(WireMock.matchingJsonPath("$.baseUrl", WireMock.equalTo("http://localhost:8081")))
                .withRequestBody(WireMock.matchingJsonPath("$.healthCheckUrl", WireMock.equalTo("http://localhost:8081/health")))
                .withRequestBody(WireMock.matchingJsonPath("$.frontendPlayMountUrl", WireMock.equalTo("http://localhost:5174/play/chess/match")))
                .withRequestBody(WireMock.matchingJsonPath("$.gameSpecs.title", WireMock.equalTo("Blitz Chess")))
                .withRequestBody(WireMock.matchingJsonPath("$.achievements")));
    }

    @Test
    void shouldCrash_WhenPlatformIsDown() {
        // Arrange
        WireMock.stubFor(WireMock.post(WireMock.urlEqualTo("/api/games/register"))
                .willReturn(WireMock.aResponse()
                        .withStatus(500)));

        // Act & Assert: expect an exception when trying to register
        assertThrows(RuntimeException.class, () -> {
            serviceRegistration.registerService();
        });

        WireMock.verify(WireMock.postRequestedFor(WireMock.urlEqualTo("/api/games/register")));
    }

    @Test
    void shouldNotRegister_WhenRegistrationIsDisabled() throws Exception {
        // Given: registration is disabled via properties

        // When: service starts
        serviceRegistration.run();

        // Then: no request was sent
        WireMock.verify(0, WireMock.postRequestedFor(WireMock.urlEqualTo("/api/games/register")));
    }

}