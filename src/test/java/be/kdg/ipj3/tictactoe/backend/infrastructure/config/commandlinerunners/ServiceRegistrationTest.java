package be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.tictactoe.config.TestContainersConfig;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.wiremock.spring.EnableWireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Import(TestContainersConfig.class)
@ActiveProfiles("test")
@EnableWireMock
@TestPropertySource(properties = {
        "service.registration.required=false",
        "service.registration.version=1",
        "service.registration.apiBaseUrl=http://localhost:8081/api",
        "service.registration.healthCheckUrl=http://localhost:8081/health",
        "service.registration.url=http://localhost:${wiremock.server.port}"
})
class ServiceRegistrationTest {

    @Autowired
    private ServiceRegistration serviceRegistration;

    @Test
    void shouldRegisterSuccessfully_WhenPlatformIsUp() {
        // Given: platform is up and return 201
        stubFor(post(urlEqualTo("/api/games/register"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")));

        // When: service starts
        serviceRegistration.registerService();

        // then: request was sent with correct information
        verify(postRequestedFor(urlEqualTo("/api/games/register"))
                .withRequestBody(matchingJsonPath("$.gameId", equalTo("tictactoe")))
                .withRequestBody(matchingJsonPath("$.apiBaseUrl", equalTo("http://localhost:8081/api")))
                .withRequestBody(matchingJsonPath("$.healthCheckUrl", equalTo("http://localhost:8081/health")))
                .withRequestBody(matchingJsonPath("$.version", equalTo("1"))));
    }

    @Test
    void shouldCrash_WhenPlatformIsDown() {
        // Given: platform returns 500
        stubFor(post(urlEqualTo("/api/games/register"))
                .willReturn(aResponse()
                        .withStatus(500)));

        // When & Then: registration should fail
        assertThrows(RuntimeException.class, () -> serviceRegistration.registerService());

        verify(postRequestedFor(urlEqualTo("/api/games/register")));
    }

    @Test
    void shouldNotRegister_WhenRegistrationIsDisabled() throws Exception {
        // Given: registration is disabled via properties

        // When: service starts
        serviceRegistration.run();

        // Then: no request was sent
        verify(0, postRequestedFor(urlEqualTo("/api/games/register")));
    }

}