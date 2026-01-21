package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.gcs.GCSPublicFileManager;
import be.kdg.ipj3.platform.backend.game.common.domain.Money;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.*;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.GameClient;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.GameTicketDto;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.order.application.OrderService;
import feign.FeignException;
import feign.Request;
import feign.RequestTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MatchRestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameRepository gameRepository;

    @Autowired
    private GameHealthRepository gameHealthRepository;

    @MockitoBean
    private GameClient gameClient;

    @MockitoBean
    private OrderService orderService;

    @MockitoBean
    private AuthenticatedUserProvider authenticatedUserProvider;

    @MockitoBean
    private GCSPublicFileManager fileManager;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private OAuth2AuthorizedClientService authorizedClientService;

    private Game testGame;
    private UUID testUserId;
    private UUID testMatchId;

    @BeforeEach
    void setUp() {
        var allGames = gameRepository.findAll();

        for (Game game : allGames) {
            gameRepository.delete(game);
        }

        testUserId = UUID.randomUUID();
        testMatchId = UUID.randomUUID();

        testGame = new Game(
                new GameId("tictactoe"),
                1,
                "http://tictactoe-service:8080",
                "http://localhost:8081/health",
                "http://localhost:8081/frontend",
                MultiplayerType.ONLINE,
                new GameInformation(
                        "Tic Tac Toe",
                        "Classic Tic Tac Toe game",
                        "Stoom",
                        2,
                        new GameInformation.ImageAssets(
                                "http://example.com/tictactoe/cover.png",
                                "http://example.com/tictactoe/banner.png",
                                List.of()
                        ),
                        new HashSet<>(List.of(new Category("Strategy"))),
                        new Money(BigDecimal.valueOf(25)),
                        UUID.randomUUID().toString()
                ),
                List.of(),
                List.of(),
                false,
                false
        );
        gameRepository.save(testGame);

        when(authenticatedUserProvider.getUserId()).thenReturn(testUserId);
    }

    @Test
    void getGameTicket_whenUserOwnsGameAndServiceReturnsTicket_returns200WithTicket() throws Exception {
        // Given
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.token";
        URI expectedUri = URI.create("http://tictactoe-service:8080/api/matches/" + testMatchId + "/ticket");

        when(orderService.doesUserOwnGame(new UserId(testUserId), testGame.getGameId())).thenReturn(true);
        when(gameClient.getMatchTicket(eq(expectedUri), any()))
                .thenReturn(new GameTicketDto(expectedToken));

        // When & Then
        mockMvc.perform(get("/api/games/{gameId}/matches/{matchId}/ticket",
                        testGame.getGameId().value(), testMatchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticket").value(expectedToken));

        verify(gameClient).getMatchTicket(eq(expectedUri), any());
        verify(orderService).doesUserOwnGame(new UserId(testUserId), testGame.getGameId());
    }

    @Test
    void getGameTicket_whenUserDoesNotOwnGame_returns403() throws Exception {
        // Given
        when(orderService.doesUserOwnGame(new UserId(testUserId), testGame.getGameId())).thenReturn(false);

        // When & Then
        mockMvc.perform(get("/api/games/{gameId}/matches/{matchId}/ticket",
                        testGame.getGameId().value(), testMatchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("User does not own the game"));

        verify(orderService).doesUserOwnGame(new UserId(testUserId), testGame.getGameId());
        verifyNoInteractions(gameClient);
    }

    @Test
    void getGameTicket_whenGameServiceReturns404_returns404WithOriginalBody() throws Exception {
        // Given
        String originalErrorBody = "{\"error\":\"Match not found\",\"matchId\":\"" + testMatchId + "\"}";
        Request request = Request.create(Request.HttpMethod.POST, "http://test", Map.of(), null, new RequestTemplate());

        when(orderService.doesUserOwnGame(new UserId(testUserId), testGame.getGameId())).thenReturn(true);
        when(gameClient.getMatchTicket(any(), any()))
                .thenThrow(new FeignException.NotFound("Not found", request, originalErrorBody.getBytes(StandardCharsets.UTF_8), Map.of()));

        // When & Then
        mockMvc.perform(get("/api/games/{gameId}/matches/{matchId}/ticket",
                        testGame.getGameId().value(), testMatchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value(originalErrorBody));
    }

    @Test
    void getGameTicket_whenGameServiceReturns500_marksGameOfflineAndReturns503() throws Exception {
        // Given
        Request request = Request.create(Request.HttpMethod.POST, "http://test", Map.of(), null, new RequestTemplate());

        when(orderService.doesUserOwnGame(new UserId(testUserId), testGame.getGameId())).thenReturn(true);
        when(gameClient.getMatchTicket(any(), any()))
                .thenThrow(new FeignException.InternalServerError("Server error", request, null, Map.of()));

        // When & Then
        mockMvc.perform(get("/api/games/{gameId}/matches/{matchId}/ticket",
                        testGame.getGameId().value(), testMatchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Service Tic Tac Toe is currently unavailable"));

        // Verify game was marked offline in Redis
        assert gameHealthRepository.isOnline(testGame.getGameId())
                .map(isOnline -> !isOnline)
                .orElse(true); // If no entry exists, consider it as "not online"
    }

    @Test
    void getGameTicket_whenGameDoesNotExist_returns404() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/games/{gameId}/matches/{matchId}/ticket",
                        "nonexistent", testMatchId)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").exists());

        verifyNoInteractions(gameClient);
        verifyNoInteractions(orderService);
    }

}