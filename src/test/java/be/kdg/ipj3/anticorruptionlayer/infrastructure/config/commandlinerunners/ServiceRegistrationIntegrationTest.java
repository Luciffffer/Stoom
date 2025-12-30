package be.kdg.ipj3.anticorruptionlayer.infrastructure.config.commandlinerunners;

import be.kdg.ipj3.anticorruptionlayer.config.TestContainersConfig;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.RabbitMQConstants;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameRegisteredMessage;
import com.github.tomakehurst.wiremock.client.WireMock;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.EnableWireMock;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.awaitility.Awaitility.await;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@EnableWireMock
@Import(TestContainersConfig.class)
@TestPropertySource(properties = {
        "service.platform.registration.required=false",
        "service.platform.registration.version=1",
        "service.platform.registration.baseUrl=http://localhost:8080",
        "service.platform.registration.healthCheckUrl=http://localhost:8080/health",
        "service.platform.url=http://localhost:${wiremock.server.port}",
        "service.game-server.url=http://localhost:${wiremock.server.port}"
})
class ServiceRegistrationIntegrationTest {

    @Value("${service.platform.registration.gameId}")
    private String gameId;

    @Autowired
    private ServiceRegistration serviceRegistration;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @MockitoBean
    private OAuth2AuthorizedClientManager authorizedClientManager;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @BeforeEach
    void setUp() {
        WireMock.reset();
    }

    @Test
    void shouldInitiateHandshakeWithGameServerOnStartup() {
        // Arrange
        stubFor(post(urlMatching("/api/platform/register/.*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"success\"}")));

        // Act
        serviceRegistration.registerToGameServer();

        // Assert
        verify(postRequestedFor(urlMatching("/api/platform/register/.*")));
    }

    @Test
    void shouldCompleteRegistrationWithPlatformWhenGameRegisteredEventReceived() {
        // Arrange
        UUID registrationId = UUID.randomUUID();
        stubFor(post(urlEqualTo("/api/games/register"))
                .willReturn(aResponse().withStatus(200)));

        GameRegisteredMessage message = new GameRegisteredMessage(
                registrationId,
                "http://frontend.url",
                "http://picture.url",
                List.of(new GameRegisteredMessage.Achievement("ACH_1", "Desc 1")),
                "GameRegistered",
                Timestamp.from(Instant.now())
        );

        // Act
        rabbitTemplate.convertAndSend(RabbitMQConstants.GAME_EXCHANGE_NAME, RabbitMQConstants.GAME_REGISTERED, message);

        // Assert
        await().atMost(10, TimeUnit.SECONDS).untilAsserted(() -> {
            verify(postRequestedFor(urlEqualTo("/api/games/register"))
                    .withRequestBody(matchingJsonPath("$.gameId", equalTo(gameId)))
            );
        });
    }

    @Test
    void shouldNotRegisterWithPlatformWhenInvalidEventReceived() {
        // Arrange
        stubFor(post(urlEqualTo("/api/games/register")).willReturn(aResponse().withStatus(200)));
        GameRegisteredMessage invalidMessage = new GameRegisteredMessage(
                null, "http://frontend.url", "http://picture.url", null, "GameRegistered", Timestamp.from(Instant.now())
        );

        // Act
        rabbitTemplate.convertAndSend(RabbitMQConstants.GAME_EXCHANGE_NAME, RabbitMQConstants.GAME_REGISTERED, invalidMessage);

        // Assert
        try {
            Thread.sleep(2000);
        } catch (InterruptedException ignored) {
        }
        verify(0, postRequestedFor(urlEqualTo("/api/games/register")));
    }
}
