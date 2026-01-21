package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchRepository;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.match.events.MovePlayedEvent;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.AiPlayerClient;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveRequest;
import be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto.AiMoveResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class MatchServiceAiMoveTest {

    private MatchService service;
    private MatchRepository repo;
    private SessionRepository sessions;
    private ApplicationEventPublisher publisher;
    private AiPlayerClient aiClient;

    @BeforeEach
    void setUp() {
        repo = mock(MatchRepository.class);
        sessions = mock(SessionRepository.class);
        publisher = mock(ApplicationEventPublisher.class);
        aiClient = mock(AiPlayerClient.class);

        service = new MatchService(repo, sessions, publisher, aiClient);
    }

    @Test
    void aiMoveIsAppliedAndPublished() {
        Match match = new Match();
        SessionId player = SessionId.create();

        match.startGame(List.of(player), MatchType.AI, "hard");

        // Force HUMAN turn (human must move first)
        match._setCurrentPlayerForTest(player);

        Session s = mock(Session.class);
        when(s.getSymbol()).thenReturn(Symbol.X);

        when(repo.findById(match.getId())).thenReturn(Optional.of(match));
        when(sessions.findById(player)).thenReturn(Optional.of(s));

        // AI response
        AiMoveResponse response = new AiMoveResponse(new int[]{1,1}, null);
        when(aiClient.getBestMove(any(AiMoveRequest.class))).thenReturn(response);

        // Human move triggers AI move
        service.playMove(match.getId(), player, 0, 0);

        // ASSERT domain events
        ArgumentCaptor<Object> eventCaptor = ArgumentCaptor.forClass(Object.class);
        verify(publisher, atLeastOnce()).publishEvent(eventCaptor.capture());

        assertThat(eventCaptor.getAllValues())
                .anyMatch(e -> e instanceof MovePlayedEvent);

        // ASSERT AI move performed
        assertThat(match.getBoard().getGrid()[1][1])
                .isEqualTo(match.getAiSymbol().name());
    }

    @Test
    void aiServiceCallUsesCorrectPayload() {
        Match match = new Match();
        SessionId player = SessionId.create();
        match.startGame(List.of(player), MatchType.AI, "easy");

        Session s = mock(Session.class);
        when(s.getSymbol()).thenReturn(Symbol.X);

        when(repo.findById(match.getId())).thenReturn(Optional.of(match));
        when(sessions.findById(player)).thenReturn(Optional.of(s));

        match._setCurrentPlayerForTest(player);

        when(aiClient.getBestMove(any())).thenReturn(new AiMoveResponse(new int[]{0,0}, null));

        service.playMove(match.getId(), player, 1, 1);

        ArgumentCaptor<AiMoveRequest> req = ArgumentCaptor.forClass(AiMoveRequest.class);

        verify(aiClient).getBestMove(req.capture());

        assertThat(req.getValue().currentPlayer()).isEqualTo(match.getAiSymbol().name());
        assertThat(req.getValue().board()).hasDimensions(3,3);
        assertThat(req.getValue().difficulty()).isEqualTo("easy");
    }

    @Test
    void aiServiceCallUsesDefaultDifficultyWhenNotSet() {
        Match match = new Match();
        SessionId player = SessionId.create();
        match.startGame(List.of(player), MatchType.AI, null); // No difficulty set

        Session s = mock(Session.class);
        when(s.getSymbol()).thenReturn(Symbol.X);

        when(repo.findById(match.getId())).thenReturn(Optional.of(match));
        when(sessions.findById(player)).thenReturn(Optional.of(s));

        match._setCurrentPlayerForTest(player);

        when(aiClient.getBestMove(any())).thenReturn(new AiMoveResponse(new int[] { 0, 0 }, null));

        service.playMove(match.getId(), player, 1, 1);

        ArgumentCaptor<AiMoveRequest> req = ArgumentCaptor.forClass(AiMoveRequest.class);
        verify(aiClient).getBestMove(req.capture());

        // Default to "hard" for backward compatibility
        assertThat(req.getValue().difficulty()).isEqualTo("hard");
    }
}