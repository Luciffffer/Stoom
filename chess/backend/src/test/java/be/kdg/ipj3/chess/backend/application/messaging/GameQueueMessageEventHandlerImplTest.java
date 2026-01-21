package be.kdg.ipj3.chess.backend.application.messaging;

import be.kdg.ipj3.chess.backend.application.messaging.dto.HumanPlayerDto;
import be.kdg.ipj3.chess.backend.application.user.UserService;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.lobby.LobbyId;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class GameQueueMessageEventHandlerImplTest {

    @Mock
    private UserService userService;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private GameEventPublisher publisher;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    private GameQueueMessageEventHandlerImpl handler;

    @BeforeEach
    void setUp() {
        handler = new GameQueueMessageEventHandlerImpl(userService, matchRepository, publisher, domainEventPublisher);
    }

    @Test
    void handleLobbyStartRequest_withTwoHumanPlayers_createsMatchAndPublishesEvent() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId1 = new UserId(UUID.randomUUID());
        var userId2 = new UserId(UUID.randomUUID());

        var humanPlayer1 = new HumanPlayerDto(userId1, "Player1", URI.create("http://avatar1.png"));
        var humanPlayer2 = new HumanPlayerDto(userId2, "Player2", URI.create("http://avatar2.png"));
        var humanPlayers = List.of(humanPlayer1, humanPlayer2);

        var user1 = mock(User.class);
        var user2 = mock(User.class);
        when(user1.getId()).thenReturn(userId1);
        when(user2.getId()).thenReturn(userId2);

        when(userService.createOrUpdateUser(eq(userId1), eq("Player1"), eq(URI.create("http://avatar1.png"))))
                .thenReturn(user1);
        when(userService.createOrUpdateUser(eq(userId2), eq("Player2"), eq(URI.create("http://avatar2.png"))))
                .thenReturn(user2);

        // Act
        handler.handleLobbyStartRequest(lobbyId, humanPlayers, List.of());

        // Assert
        verify(matchRepository).save(any(Match.class));

        var eventCaptor = ArgumentCaptor.forClass(GameMatchCreatedMessage.class);
        verify(publisher).publishMatchCreated(eventCaptor.capture());

        var capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.gameId()).isEqualTo("blitz-chess");
        assertThat(capturedEvent.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(capturedEvent.matchId()).isNotNull();
    }

    @Test
    void handleLobbyStartRequest_withOneHumanAndOneAiPlayer_createsMatchSuccessfully() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId = new UserId(UUID.randomUUID());
        var aiBotId = new AiBotId("easy");

        var humanPlayer = new HumanPlayerDto(userId, "Human", URI.create("http://avatar.png"));
        var user = mock(User.class);
        when(user.getId()).thenReturn(userId);

        when(userService.createOrUpdateUser(eq(userId), eq("Human"), eq(URI.create("http://avatar.png"))))
                .thenReturn(user);

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(humanPlayer), List.of(aiBotId));

        // Assert
        verify(userService).createOrUpdateUser(userId, "Human", URI.create("http://avatar.png"));
        verify(matchRepository).save(any(Match.class));
        verify(publisher).publishMatchCreated(any(GameMatchCreatedMessage.class));
        verify(publisher, never()).publishMatchCreationError(any());
    }

    @Test
    void handleLobbyStartRequest_withTwoAiPlayers_publishesErrorMessage() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var aiBotId1 = new AiBotId("easy");
        var aiBotId2 = new AiBotId("easy");

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(), List.of(aiBotId1, aiBotId2));

        // Assert
        verify(userService, never()).createOrUpdateUser(any(), any(), any());
        verify(matchRepository, never()).save(any());
        verify(publisher).publishMatchCreationError(any(GameMatchCreationErrorMessage.class));
    }

    @Test
    void handleLobbyStartRequest_whenUserServiceThrowsException_publishesErrorMessage() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId = new UserId(UUID.randomUUID());
        var humanPlayer = new HumanPlayerDto(userId, "Player", URI.create("http://avatar.png"));

        when(userService.createOrUpdateUser(any(), any(), any()))
                .thenThrow(new RuntimeException("Database connection failed"));

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(humanPlayer, humanPlayer), List.of());

        // Assert
        verify(matchRepository, never()).save(any());
        verify(publisher, never()).publishMatchCreated(any());

        var errorCaptor = ArgumentCaptor.forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        var errorMessage = errorCaptor.getValue();
        assertThat(errorMessage.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(errorMessage.errorMessage()).contains("Failed to create match");
        assertThat(errorMessage.errorMessage()).contains("Database connection failed");
    }

    @Test
    void handleLobbyStartRequest_whenMatchRepositoryThrowsException_publishesErrorMessage() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId = new UserId(UUID.randomUUID());
        var humanPlayer = new HumanPlayerDto(userId, "Player", URI.create("http://avatar.png"));

        var user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(userService.createOrUpdateUser(any(), any(), any())).thenReturn(user);
        doThrow(new RuntimeException("Failed to save match"))
                .when(matchRepository).save(any(Match.class));

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(humanPlayer, humanPlayer), List.of());

        // Assert
        verify(publisher, never()).publishMatchCreated(any());

        var errorCaptor = ArgumentCaptor.forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        var errorMessage = errorCaptor.getValue();
        assertThat(errorMessage.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(errorMessage.errorMessage()).contains("Failed to save match");
    }

    @Test
    void handleLobbyStartRequest_createsUsersBeforeSavingMatch() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId = new UserId(UUID.randomUUID());
        var humanPlayer = new HumanPlayerDto(userId, "Player", URI.create("http://avatar.png"));

        var user = mock(User.class);
        when(user.getId()).thenReturn(userId);
        when(userService.createOrUpdateUser(any(), any(), any())).thenReturn(user);

        var inOrder = inOrder(userService, matchRepository);

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(humanPlayer, humanPlayer), List.of());

        // Assert
        inOrder.verify(userService, times(2)).createOrUpdateUser(any(), any(), any());
        inOrder.verify(matchRepository).save(any(Match.class));
    }

    @Test
    void handleLobbyStartRequest_whenPlayerAlreadyInMatch_publishesErrorMessage() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var userId1 = new UserId(UUID.randomUUID());
        var userId2 = new UserId(UUID.randomUUID());
        var existingMatchId = UUID.randomUUID();

        var humanPlayer1 = new HumanPlayerDto(userId1, "user-a", URI.create("http://avatar1.png"));
        var humanPlayer2 = new HumanPlayerDto(userId2, "user-b", URI.create("http://avatar2.png"));

        var user1 = mock(User.class);
        var user2 = mock(User.class);
        when(user1.getId()).thenReturn(userId1);
        when(user2.getId()).thenReturn(userId2);

        when(userService.createOrUpdateUser(eq(userId1), eq("user-a"), any())).thenReturn(user1);
        when(userService.createOrUpdateUser(eq(userId2), eq("user-b"), any())).thenReturn(user2);

        // user-a is already in an active match
        var existingMatch = mock(Match.class);
        when(matchRepository.findActiveMatchByUserId(userId1)).thenReturn(Optional.of(existingMatch));

        // Act
        handler.handleLobbyStartRequest(lobbyId, List.of(humanPlayer1, humanPlayer2), List.of());

        // Assert
        verify(matchRepository, never()).save(any(Match.class));
        verify(publisher, never()).publishMatchCreated(any());

        var errorCaptor = ArgumentCaptor.forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        var errorMessage = errorCaptor.getValue();
        assertThat(errorMessage.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(errorMessage.errorMessage()).contains("User with id " + userId1.value() + " is already in an active match");
    }

}