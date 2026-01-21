package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.game.api.dtos.AchievementDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.AiBotDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto.GameRegistrationRequest;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Category;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameInformation;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.DbGameRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

import static com.github.tomakehurst.wiremock.client.WireMock.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.rabbitmq.listener.direct.auto-startup=false",
        "spring.modulith.events.amqp.enabled=false"

})
@AutoConfigureMockMvc
@EnableWireMock(
        @ConfigureWireMock(
                port = 8089
        )
)

class GameRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private DbGameRepository gameRepository;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    @MockitoBean
    private ChatBotClient chatbotClient;

    private final String wiremockBaseUrl = "http://localhost:8089";

    @BeforeEach
    void setup() {
        setupWireMock();
        setupMocks();
    }

    @AfterEach
    void tearDown() {
        List<Game> games = gameRepository.findAll();

        for (Game game : games) {
            gameRepository.delete(game);
        }

        WireMock.reset();
    }

    private void setupWireMock() {
        stubFor(WireMock.get(urlEqualTo("/game-images/chess.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/chess-thumb.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/screenshot.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/screenshot2.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/achievement1.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/achievement2.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));

        stubFor(WireMock.get(urlEqualTo("/game-images/bot_icon1.png"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "image/png")
                        .withBody(createMockImageBytes())));
    }

    private void setupMocks() {
        Blob mockBlob = mock(Blob.class);
        when(mockBlob.getName()).thenReturn("games/chess/cover.png");
        when(mockBlob.getMediaLink()).thenReturn("http://storage.googleapis.com/bucket/games/chess/cover.png");

        when(storage.create(
                Mockito.any(BlobInfo.class),
                Mockito.any(byte[].class)
        )).thenReturn(mockBlob);

        when(storage.delete(Mockito.anyString())).thenReturn(true);
    }

    private byte[] createMockImageBytes() {
        // Simple 1x1 PNG image bytes
        return new byte[]{
                (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
        };
    }

    // region game registration

    @Test
    void shouldRegisterGameSuccessfully() throws Exception {
        // Given
        var request = new GameRegistrationRequest(
                "chess",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("chess"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.gameSpecs.title").value("Chess"))
                .andExpect(jsonPath("$.achievements[0].id").value("achv1"))
                .andExpect(jsonPath("$.achievements[1].id").value("achv2"));

        // Verify game is persisted
        var game = gameRepository.findById(new GameId("chess"));
        assertTrue(game.isPresent());
        assertEquals(1, game.get().getVersion());
        assertEquals("Chess", game.get().getGameInformation().title());
        assertEquals("First Win", game.get().getAchievements().getFirst().name());
        assertEquals("Champion", game.get().getAchievements().get(1).name());

        // Verfiy images were fetched and stored
        verify(getRequestedFor(urlEqualTo("/game-images/chess.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/chess-thumb.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot2.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/achievement1.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/achievement2.png")));

        Mockito.verify(storage, atLeast(6)).create(Mockito.any(BlobInfo.class), Mockito.any(byte[].class));
    }

    @Test
    void shouldRegisterGameSuccessfully_WithZeroAchievementsAndAiBots() throws Exception {
        // Given
        var request = new GameRegistrationRequest(
                "puzzle",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Puzzle Game",
                        "Challenging puzzle game",
                        "Puzzle Inc.",
                        new ArrayList<>(List.of("Puzzle")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(), // No achievements
                new ArrayList<>(), // No AI bots
                "Game rules",
                false,
                false
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("puzzle"))
                .andExpect(jsonPath("$.version").value(1))
                .andExpect(jsonPath("$.gameSpecs.title").value("Puzzle Game"))
                .andExpect(jsonPath("$.achievements").isEmpty());

        // Verify game is persisted
        var game = gameRepository.findById(new GameId("puzzle"));
        assertTrue(game.isPresent());
        assertEquals(1, game.get().getVersion());
        assertEquals("Puzzle Game", game.get().getGameInformation().title());
        assertTrue(game.get().getAchievements().isEmpty());

        // Verfiy images were fetched and stored
        verify(getRequestedFor(urlEqualTo("/game-images/chess.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/chess-thumb.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot2.png")));

        Mockito.verify(storage, Mockito.atMost(4)).create(Mockito.any(BlobInfo.class), Mockito.any(byte[].class));
    }

    @Test
    void shouldReturnIdempotentResponseWhenGameRegistersTwice() throws Exception {
        // Given - First registration
        var request = new GameRegistrationRequest(
                "chess2",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());

        long initialCount = gameRepository.count();

        // When - Second registration (idempotent)
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value("chess2"))
                .andExpect(jsonPath("$.version").value(1));

        // Then - No new game created
        assertEquals(gameRepository.count(), initialCount);

        // Verfiy images were fetched and stored
        verify(getRequestedFor(urlEqualTo("/game-images/chess.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/chess-thumb.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot.png")));
        verify(getRequestedFor(urlEqualTo("/game-images/screenshot2.png")));

        // Max 7 uploads should have happened (from first request)
        Mockito.verify(storage, Mockito.atMost(7)).create(Mockito.any(BlobInfo.class), Mockito.any(byte[].class));
    }

    @Test
    void shouldReturnForbiddenWhenNoGameRole() throws Exception {
        // Given
        var request = new GameRegistrationRequest(
                "chess",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()) // No ROLE_game authority
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnBadRequestWhenMissingFields() throws Exception {
        // Given - Missing gameId
        var request = new GameRegistrationRequest(
                null,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnServiceUnavailableWhenImageDownloadFails() throws Exception {
        // Given - Image URL that returns 404
        var request = new GameRegistrationRequest(
                "chess3",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Chess",
                        "Classic Chess game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/nonexistent.png", // This will 404
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        // When & Then
        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isServiceUnavailable());
    }

    @Test
    void shouldUpdateToNewVersion() throws Exception {
        // Given - First registration
        var initialRequest = new GameRegistrationRequest(
                "checkers",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Checkers",
                        "Classic Checkers game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(initialRequest)))
                .andExpect(status().isCreated());

        // When - Update to version 2
        var updateRequest = new GameRegistrationRequest(
                "checkers",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                2,
                MultiplayerType.ONLINE,
                new GameSpecsDto(
                        "Checkers Deluxe",
                        "Enhanced Checkers game",
                        "Board Games Inc.",
                        new ArrayList<>(List.of("Strategy")),
                        2,
                        wiremockBaseUrl + "/game-images/chess.png",
                        wiremockBaseUrl + "/game-images/chess-thumb.png",
                        new ArrayList<>(
                                List.of(
                                        wiremockBaseUrl + "/game-images/screenshot.png",
                                        wiremockBaseUrl + "/game-images/screenshot2.png"
                                )
                        ),
                        BigDecimal.valueOf(3.99)
                ),
                new ArrayList<>(
                        List.of(
                                new AchievementDto(
                                        "achv1",
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new AchievementDto(
                                        "achv2",
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(
                        List.of(
                                new AiBotDto(
                                        "bot1",
                                        "Easy Bot",
                                        wiremockBaseUrl + "/game-images/bot_icon1.png",
                                        1
                                )
                        )
                ),
                "Game rules",
                false,
                false
        );

        mockMvc.perform(post("/api/games/register")
                        .with(SecurityMockMvcRequestPostProcessors.jwt()
                                .authorities(new SimpleGrantedAuthority("ROLE_game")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.version").value(2))
                .andExpect(jsonPath("$.gameSpecs.title").value("Checkers Deluxe"));

        // Then - Verify updated in repository
        var game = gameRepository.findById(new GameId("checkers"));
        assertTrue(game.isPresent());
        assertEquals(2, game.get().getVersion());
        assertEquals("Checkers Deluxe", game.get().getGameInformation().title());

        // Verfiy images were fetched and stored twice (once per version)
        verify(2, getRequestedFor(urlEqualTo("/game-images/chess.png")));
        verify(2, getRequestedFor(urlEqualTo("/game-images/chess-thumb.png")));
        verify(2, getRequestedFor(urlEqualTo("/game-images/screenshot.png")));
        verify(2, getRequestedFor(urlEqualTo("/game-images/screenshot2.png")));

        Mockito.verify(storage, Mockito.atLeast(8)).create(Mockito.any(BlobInfo.class), Mockito.any(byte[].class));
    }

    @Test
    void shouldRegisterLocalGameSuccessfully() throws Exception {
        // Arrange
        var request = new GameRegistrationRequest(
                "local-chess",
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                1,
                MultiplayerType.LOCAL,
                new GameSpecsDto("Local Chess", "Desc", "Pub", List.of("Strategy"), 2, wiremockBaseUrl + "/game-images/chess.png", wiremockBaseUrl + "/game-images/chess-thumb.png", List.of(), BigDecimal.valueOf(3.99)),
                List.of(),
                List.of(),
                "Rules",
                false,
                false
        );

        // Act
        var result = mockMvc.perform(post("/api/games/register")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_game")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.multiplayerType").value("LOCAL"));

        var persistedGame = gameRepository.findById(new GameId("local-chess"));
        assertTrue(persistedGame.isPresent());
        assertEquals(MultiplayerType.LOCAL, persistedGame.get().getMultiplayerType());
    }

    @Test
    void shouldDefaultToOnlineWhenTypeIsMissing() throws Exception {
        // Arrange
        String jsonRequest = """
                {
                    "gameId": "legacy-game",
                    "baseUrl": "http://api",
                    "healthCheckUrl": "http://health",
                    "frontendPlayMountUrl": "http://mount",
                    "version": 1,
                    "gameSpecs": {
                        "title": "Oldie", "description": "Desc", "publisher": "Pub",
                        "categories": ["test"], "playerCount": 2,
                        "coverImageUrl": "%s/game-images/chess.png",
                        "bannerImageUrl": "%s/game-images/chess-thumb.png",
                        "screenshotUrls": [], "price": 0
                    },
                    "achievements": [], "supportedAiBots": [], "gameRules": "Rules"
                }
                """.formatted(wiremockBaseUrl, wiremockBaseUrl);

        // Act
        var result = mockMvc.perform(post("/api/games/register")
                .with(SecurityMockMvcRequestPostProcessors.jwt().authorities(new SimpleGrantedAuthority("ROLE_game")))
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonRequest));

        // Assert
        result.andExpect(status().isCreated())
                .andExpect(jsonPath("$.multiplayerType").value("ONLINE"));

        var persistedGame = gameRepository.findById(new GameId("legacy-game"));
        assertTrue(persistedGame.isPresent());
        assertEquals(MultiplayerType.ONLINE, persistedGame.get().getMultiplayerType());
    }

    @Test
    void shouldIncludeMultiplayerTypeInGameDetails() throws Exception {
        // Arrange
        var gameId = new GameId("fetch-test");
        gameRepository.save(new Game(
                gameId, 1, "http://api", "http://health", "http://mount", MultiplayerType.ONLINE,
                GameInformation.create(
                        "Test Game", 
                        "A long enough description for the test game", 
                        "Test Publisher", 
                        2, 
                        new GameInformation.ImageAssets("cover.png", "banner.png", List.of()), 
                        Set.of(new Category("Casual")), 
                        new Money(BigDecimal.ZERO), 
                        "Rules"
                ),
                List.of(), List.of(),
                false,
                false
        ));

        // Act
        var result = mockMvc.perform(get("/api/games/" + gameId.value()));

        // Assert
        result.andExpect(status().isOk())
                .andExpect(jsonPath("$.multiplayerType").value("ONLINE"));
    }

    // endregion

    // region get all games

    @Test
    void anonymousUserShouldGetAllGames() throws Exception {
        // Given 2 games in repository
        gameRepository.save(new Game(
                new GameId("game1"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game One",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("game2"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game Two",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].id").value("game2"))
                .andExpect(jsonPath("$[0].id").value("game1"));
    }

    @Test
    void shouldReturnEmptyListWhenNoGames() throws Exception {
        // Given - No games in repository

        // When & Then
        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    // endregion

    // region search games

    @Test
    void shouldMatchMultipleGames_WhenSearching() throws Exception {
        // Given - 2 games in repository
        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Checkers",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Chess",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?query=ch"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("chess"))
                .andExpect(jsonPath("$[1].id").value("checkers"));
    }

    @Test
    void shouldMatchOneGame_WhenSearching() throws Exception {
        // Given - 2 games in repository
        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Checkers",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Chess",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("test"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?query=ches"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("chess"));
    }

    @Test
    void shouldReturnMultipleGames_WhenSearchingByCategory() throws Exception {
        // Given - 3 games in repository
        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game One",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game Two",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("puzzlemania"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game Three",
                        "Third Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("puzzle"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?categories[]=strategy"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("checkers"))
                .andExpect(jsonPath("$[1].id").value("chess"));
    }

    @Test
    void shouldReturnEmptyList_WhenSearchingByNonExistentCategory() throws Exception {
        // Given - 2 games in repository
        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game One",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game Two",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?categories[]=adventure"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void shouldReturnGamesSortedAlphabetically_WhenSortingByAZ() throws Exception {
        // Given - 2 games in repository
        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game A",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game B",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(
                        List.of(
                                new Achievement(
                                        new AchievementId("achv1"),
                                        "First Win",
                                        "Awarded for winning your first game",
                                        wiremockBaseUrl + "/game-images/achievement1.png"
                                ),
                                new Achievement(
                                        new AchievementId("achv2"),
                                        "Champion",
                                        "Awarded for winning 100 games",
                                        wiremockBaseUrl + "/game-images/achievement2.png"
                                )
                        )
                ),
                new ArrayList<>(),
                LocalDateTime.now(),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?sort=a-z"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].gameSpecs.title").value("Game A"))
                .andExpect(jsonPath("$[1].gameSpecs.title").value("Game B"));
    }

    @Test
    void shouldReturnGamesSortedByOldest_WhenSortingByOldest() throws Exception {
        // Given - 2 games in repository with different registration dates
        gameRepository.save(new Game(
                new GameId("chess"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game A",
                        "First Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(),
                new ArrayList<>(),
                LocalDateTime.now().minusDays(10),
                LocalDateTime.now().minusDays(5),
                false,
                false
        ));

        gameRepository.save(new Game(
                new GameId("checkers"),
                1,
                "http://localhost:8080/api",
                "http://localhost:8080/actuator/health",
                "http://localhost:8080/mount",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Game B",
                        "Second Game",
                        "Game Studios",
                        4,
                        new GameInformation.ImageAssets(
                                "path/to/cover1.png",
                                "path/to/banner1.png",
                                List.of("path/to/screen1.png", "path/to/screen2.png")
                        ),
                        new HashSet<>(Set.of(new Category("strategy"))),
                        new Money(BigDecimal.valueOf(3.99)),
                        UUID.randomUUID().toString()
                ),
                new ArrayList<>(),
                new ArrayList<>(),
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now(),
                false,
                false
        ));

        // When & Then
        mockMvc.perform(get("/api/games/search?sort=oldest"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("chess"))
                .andExpect(jsonPath("$[1].id").value("checkers"));
    }

    // endregion

}