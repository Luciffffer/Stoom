package be.kdg.ipj3.tictactoe.backend.application.messaging;

import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.tictactoe.backend.application.AiBotService;
import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher.GameEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class GameMessageEventHandlerImplTest {

    private GameMessageEventHandlerImpl handler;
    private SessionService sessionService;
    private MatchService matchService;
    private AiBotService aiBotService;
    private GameEventPublisher publisher;

    @BeforeEach
    void setUp() {
        sessionService = mock(SessionService.class);
        matchService = mock(MatchService.class);
        aiBotService = mock(AiBotService.class);
        publisher = mock(GameEventPublisher.class);

        handler = new GameMessageEventHandlerImpl(sessionService, matchService, aiBotService, publisher);
    }

    @Test
    void handleLobbyStartRequestWithSupportedAiCreatesMatch() {
        UUID lobbyId = UUID.randomUUID();
        User user = new User(new UserId(UUID.randomUUID()), "player1");
        List<String> aiPlayers = List.of("medium");

        when(aiBotService.isSupported("medium")).thenReturn(true);
        when(sessionService.createSessionsWithoutEvent(any(), eq(true)))
                .thenReturn(Map.of(user.getUserId(), SessionId.create()));

        Match mockMatch = mock(Match.class);
        when(mockMatch.getId()).thenReturn(new be.kdg.ipj3.tictactoe.backend.domain.match.MatchId(UUID.randomUUID()));
        when(matchService.createMatch(any(), eq(MatchType.AI), eq("medium"))).thenReturn(mockMatch);

        handler.handleLobbyStartRequest(lobbyId, List.of(user), aiPlayers);

        verify(matchService).createMatch(any(), eq(MatchType.AI), eq("medium"));
        verify(publisher).publishMatchCreated(any());
        verify(publisher, never()).publishMatchCreationError(any());
    }

    @Test
    void handleLobbyStartRequestWithUnsupportedAiRejectsMatch() {
        UUID lobbyId = UUID.randomUUID();
        User user = new User(new UserId(UUID.randomUUID()), "player1");
        List<String> aiPlayers = List.of("superhard");

        when(aiBotService.isSupported("superhard")).thenReturn(false);

        handler.handleLobbyStartRequest(lobbyId, List.of(user), aiPlayers);

        // Match should NOT be created
        verify(matchService, never()).createMatch(any(), any(), any());
        verify(sessionService, never()).createSessionsWithoutEvent(any(), anyBoolean());

        // Error should be published
        ArgumentCaptor<GameMatchCreationErrorMessage> errorCaptor = ArgumentCaptor
                .forClass(GameMatchCreationErrorMessage.class);
        verify(publisher).publishMatchCreationError(errorCaptor.capture());

        assertThat(errorCaptor.getValue().errorMessage()).contains("superhard");
        assertThat(errorCaptor.getValue().errorMessage()).contains("not supported");
    }

    @Test
    void handleLobbyStartRequestWithPvpSkipsAiValidation() {
        UUID lobbyId = UUID.randomUUID();
        User user1 = new User(new UserId(UUID.randomUUID()), "player1");
        User user2 = new User(new UserId(UUID.randomUUID()), "player2");
        List<String> aiPlayers = List.of(); // Empty = PVP

        when(sessionService.createSessionsWithoutEvent(any(), eq(false)))
                .thenReturn(Map.of(
                        user1.getUserId(), SessionId.create(),
                        user2.getUserId(), SessionId.create()));

        Match mockMatch = mock(Match.class);
        when(mockMatch.getId()).thenReturn(new be.kdg.ipj3.tictactoe.backend.domain.match.MatchId(UUID.randomUUID()));
        when(matchService.createMatch(any(), eq(MatchType.PVP), isNull())).thenReturn(mockMatch);

        handler.handleLobbyStartRequest(lobbyId, List.of(user1, user2), aiPlayers);

        // AI validation should be skipped for PVP
        verify(aiBotService, never()).isSupported(any());
        verify(matchService).createMatch(any(), eq(MatchType.PVP), isNull());
    }
}