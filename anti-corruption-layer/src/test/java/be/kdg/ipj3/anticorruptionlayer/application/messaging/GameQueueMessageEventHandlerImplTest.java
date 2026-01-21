package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.lobby.LobbyId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameQueueMessageEventHandlerImplTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private GameEventPublisher publisher;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    private GameQueueMessageEventHandlerImpl handler;

    private final String gameId = "test-game";

    @BeforeEach
    void setUp() {
        handler = new GameQueueMessageEventHandlerImpl(matchRepository, publisher, domainEventPublisher);
        ReflectionTestUtils.setField(handler, "gameId", gameId);
    }

    @Test
    @DisplayName("Scenario: System handles a valid MatchStartRequest")
    void handleLobbyStartRequest_WithValidRequest_CreatesMatchAndSendsEvent() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var user1 = new UserId(UUID.randomUUID());
        var user2 = new UserId(UUID.randomUUID());
        var users = List.of(user1, user2);

        // Act
        handler.handleLobbyStartRequest(lobbyId, users);

        // Assert
        verify(matchRepository).save(any(Match.class));

        var eventCaptor = ArgumentCaptor.forClass(GameMatchCreatedMessage.class);
        verify(publisher).publishMatchCreated(eventCaptor.capture());

        var capturedEvent = eventCaptor.getValue();
        assertThat(capturedEvent.gameId()).isEqualTo(gameId);
        assertThat(capturedEvent.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(capturedEvent.matchId()).isNotNull();

        verify(domainEventPublisher).publishEvents(any(Match.class));
    }

    @Test
    @DisplayName("Scenario: System receives an invalid MatchStartRequest")
    void handleLobbyStartRequest_WhenRepositoryFails_DoesNotSendCreatedEventAndRespondsWithError() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var user1 = new UserId(UUID.randomUUID());
        var users = List.of(user1);

        doThrow(new RuntimeException("Database error"))
                .when(matchRepository).save(any(Match.class));

        // Act
        handler.handleLobbyStartRequest(lobbyId, users);

        // Assert

        verify(publisher, never()).publishMatchCreated(any());

        var errorCaptor = ArgumentCaptor.forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        var errorMessage = errorCaptor.getValue();
        assertThat(errorMessage.lobbyId()).isEqualTo(lobbyId.value());
        assertThat(errorMessage.errorMessage()).contains("Failed to create match");
    }

    @Test
    void shouldCreateMatchWhenPlayersAreAvailable() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var user1 = new UserId(UUID.randomUUID());
        var user2 = new UserId(UUID.randomUUID());
        var users = List.of(user1, user2);

        // All players are available
        when(matchRepository.findActiveMatchByUserId(any(UserId.class))).thenReturn(java.util.Optional.empty());

        // Act
        handler.handleLobbyStartRequest(lobbyId, users);

        // Assert
        verify(matchRepository).save(any(Match.class));
        verify(publisher).publishMatchCreated(any(GameMatchCreatedMessage.class));
        verify(publisher, never()).publishMatchCreationError(any());
    }

    @Test
    void shouldSendErrorMessageWhenPlayerIsBusy() {
        // Arrange
        var lobbyId = new LobbyId(UUID.randomUUID());
        var user1Id = UUID.randomUUID();
        var user1 = new UserId(user1Id);
        var user2 = new UserId(UUID.randomUUID());
        var users = List.of(user1, user2);

        // user1 is already in an active match
        when(matchRepository.findActiveMatchByUserId(user1)).thenReturn(java.util.Optional.of(mock(Match.class)));

        // Act
        handler.handleLobbyStartRequest(lobbyId, users);

        // Assert
        verify(matchRepository, never()).save(any(Match.class));
        verify(publisher, never()).publishMatchCreated(any());

        var errorCaptor = ArgumentCaptor.forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        assertThat(errorCaptor.getValue().lobbyId()).isEqualTo(lobbyId.value());
        assertThat(errorCaptor.getValue().errorMessage()).contains("already in an active match");
        assertThat(errorCaptor.getValue().errorMessage()).contains(user1Id.toString());
    }
}
