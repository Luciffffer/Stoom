package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.StompMessage;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.chatbot.infrastructure.client.ChatBotClient;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.MultiplayerType;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameSpecsDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyStatus;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.cloud.storage.Storage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static be.kdg.ipj3.platform.backend.common.infrastructure.config.websockets.WebSocketConstants.WEBSOCKET_CHANNEL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;

@SpringBootTest(properties = {
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.rabbitmq.listener.simple.auto-startup=false"
})
@AutoConfigureMockMvc
@EnableWireMock(@ConfigureWireMock(port = 0))
class LobbyWebSocketIntegrationTest {

    @Autowired
    private LobbyRepository lobbyRepository;

    @Autowired
    private LobbyService lobbyService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RedisMessageListenerContainer redisMessageListenerContainer;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private Storage storage;

    @MockitoBean
    private ClientRegistrationRepository clientRegistrationRepository;

    @MockitoBean
    private ChatBotClient chatbotClient;

    @MockitoBean
    private GameApi gameApi;

    private final List<StompMessage> receivedMessages = new java.util.concurrent.CopyOnWriteArrayList<>();
    private CountDownLatch latch;
    private boolean listenerAdded = false;

    @BeforeEach
    void setUp() {
        receivedMessages.clear();
        latch = new CountDownLatch(1);

        lenient().when(gameApi.getGameById(any())).thenAnswer(invocation -> {
            GameId id = invocation.getArgument(0);
            return createDummyGameDto(id, MultiplayerType.ONLINE);
        });

        if (!listenerAdded) {
            MessageListener listener = (message, pattern) -> {
                try {
                    StompMessage stompMessage = objectMapper.readValue(message.getBody(), StompMessage.class);
                    receivedMessages.add(stompMessage);
                    latch.countDown();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            };

            redisMessageListenerContainer.addMessageListener(listener, new ChannelTopic(WEBSOCKET_CHANNEL));
            listenerAdded = true;
        }
    }

    private GameDto createDummyGameDto(GameId gameId, MultiplayerType type) {
        return new GameDto(
                gameId.value(),
                1,
                new GameSpecsDto("Title", "Desc", "Pub", java.util.List.of("Cat"), 2, "cover", "banner", java.util.List.of(), java.math.BigDecimal.ZERO),
                java.util.List.of(),
                java.util.List.of(),
                true,
                type,
                java.time.LocalDateTime.now(),
                "mount",
                false,
                false,
                false
        );
    }

    @AfterEach
    void cleanup() {
        lobbyRepository.deleteAll();
        userRepository.deleteAll();
    }

    private PlayerId createPlayerWithUser() {
        UserId userId = UserId.create();
        User user = User.create(
                userId,
                new Email("player" + userId.id() + "@test.com"),
                new Username("player" + userId.id().toString().substring(0, 8)),
                new Name("Test", "User"),
                100
        );
        userRepository.save(user);
        return new PlayerId(userId.id());
    }

    @Test
    void shouldPublishWebSocketMessageWhenPlayerJoinsLobby() throws Exception {
        // Arrange
        var gameId = new GameId("game-1");
        var host = createPlayerWithUser();
        var newPlayer = createPlayerWithUser();

        Lobby lobby = lobbyService.createLobby(gameId, LobbyType.PRIVATE, host).lobby();

        // Act
        receivedMessages.clear();
        latch = new CountDownLatch(1);
        lobbyService.addPlayerByInviteCode(lobby.getInviteCode(), newPlayer);

        // Assert
        boolean messageReceived = latch.await(5, TimeUnit.SECONDS);
        assertThat(messageReceived).isTrue();
        assertThat(receivedMessages).isNotEmpty();

        StompMessage message = receivedMessages.get(0);
        assertThat(message.destination).isEqualTo(WebSocketTopics.lobby(lobby.getId().id()));

        LobbyDto lobbyDto = objectMapper.convertValue(message.payload, LobbyDto.class);
        assertThat(lobbyDto.humanPlayers()).hasSize(2);
        assertThat(lobbyDto.status()).isEqualTo(LobbyStatus.PREGAME);
    }

    @Test
    void shouldPublishWebSocketMessageWhenPlayerLeavesLobby(){
        // Arrange
        var gameId = new GameId("game-1");
        var player1 = createPlayerWithUser();
        var player2 = createPlayerWithUser();

        Lobby lobby = lobbyService.createLobby(gameId, LobbyType.PRIVATE, player1).lobby();
        lobbyService.addPlayerByInviteCode(lobby.getInviteCode(), player2);

        // Wait for potential previous messages to clear
        await().atMost(2, TimeUnit.SECONDS).until(() -> true);
        receivedMessages.clear();
        latch = new CountDownLatch(1);

        // Act
        lobbyService.leaveActiveLobby(player2, gameId);

        // Assert
        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            assertThat(receivedMessages).isNotEmpty();
            StompMessage message = receivedMessages.get(receivedMessages.size() - 1);
            LobbyDto lobbyDto = objectMapper.convertValue(message.payload, LobbyDto.class);
            assertThat(lobbyDto.humanPlayers()).hasSize(1);
        });
    }

    @Test
    void shouldPublishWebSocketMessageWhenPlayerTogglesReady() throws Exception {

        // Assert

        var gameId = new GameId("game-1");
        var player1 = createPlayerWithUser();
        var player2 = createPlayerWithUser();

        Lobby lobby = lobbyService.createLobby(gameId, LobbyType.PRIVATE, player1).lobby();
        lobbyService.addPlayerByInviteCode(lobby.getInviteCode(), player2);

        receivedMessages.clear();
        latch = new CountDownLatch(1);

        // Act

        lobbyService.updatePlayerReadyStatus(player1, gameId, true);

        // Assert

        boolean messageReceived = latch.await(5, TimeUnit.SECONDS);
        assertThat(messageReceived).isTrue();

        await()
                .atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    StompMessage message = receivedMessages.getLast();
                    LobbyDto lobbyDto =
                            objectMapper.convertValue(message.payload, LobbyDto.class);

                    assertThat(lobbyDto.humanPlayers())
                            .filteredOn(p -> p.playerId().equals(player1.id()))
                            .first()
                            .extracting("isReady")
                            .isEqualTo(true);
                });
    }

    @Test
    void shouldPublishWebSocketMessageWhenAllPlayersReady() throws Exception {
        // Arrange
        latch = new CountDownLatch(2);

        var gameId = new GameId("game-1");
        var player1 = createPlayerWithUser();
        var player2 = createPlayerWithUser();

        Lobby lobby = lobbyService.createLobby(gameId, LobbyType.PRIVATE, player1).lobby();
        lobbyService.addPlayerByInviteCode(lobby.getInviteCode(), player2);
        lobbyService.updatePlayerReadyStatus(player1, gameId, true);

        receivedMessages.clear();
        latch = new CountDownLatch(1);

        // Act
        lobbyService.updatePlayerReadyStatus(player2, gameId, true);

        // Assert

        boolean messageReceived = latch.await(5, TimeUnit.SECONDS);
        assertThat(messageReceived).isTrue();

        await()
                .atMost(5, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    StompMessage message = receivedMessages.getLast();
                    LobbyDto lobbyDto = objectMapper.convertValue(message.payload, LobbyDto.class);

                    assertThat(lobbyDto.status()).isEqualTo(LobbyStatus.START_REQUESTED);
                    assertThat(lobbyDto.humanPlayers()).allMatch(p -> (Boolean) p.isReady());
                });
    }

    @Test
    void shouldPublishWebSocketMessageToCorrectLobbyTopic() throws Exception {
        // Arrange

        var gameId = new GameId("game-1");
        var player = createPlayerWithUser();

        Lobby lobby = lobbyService.createLobby(gameId, LobbyType.PRIVATE, player).lobby();

        UUID expectedLobbyId = lobby.getId().id();

        // Act

        lobbyService.addPlayerByInviteCode(lobby.getInviteCode(), createPlayerWithUser());

        // Arrange

        boolean messageReceived = latch.await(5, TimeUnit.SECONDS);
        assertThat(messageReceived).isTrue();

        StompMessage message = receivedMessages.getFirst();
        assertThat(message.destination).isEqualTo(WebSocketTopics.lobby(expectedLobbyId));
    }

    @Test
    void shouldHandleMultipleSimultaneousLobbyUpdates() throws Exception {
        // Arrange
        latch = new CountDownLatch(2);

        var gameId = new GameId("game-1");
        var lobby1 = lobbyService.createLobby(gameId, LobbyType.PRIVATE, createPlayerWithUser());
        var lobby2 = lobbyService.createLobby(gameId, LobbyType.PRIVATE, createPlayerWithUser());

        // Act

        lobbyService.addPlayerByInviteCode(lobby1.lobby().getInviteCode(), createPlayerWithUser());
        lobbyService.addPlayerByInviteCode(lobby2.lobby().getInviteCode(), createPlayerWithUser());

        // Assert

        boolean messagesReceived = latch.await(5, TimeUnit.SECONDS);
        assertThat(messagesReceived).isTrue();
        assertThat(receivedMessages).hasSize(2);

        assertThat(receivedMessages)
                .extracting("destination")
                .containsExactlyInAnyOrder(
                        WebSocketTopics.lobby(lobby1.lobby().getId().id()),
                        WebSocketTopics.lobby(lobby2.lobby().getId().id())
                );
    }
}
