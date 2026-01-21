package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.aibot.AiBotServiceFacade;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.domain.match.service.GameStatusEvaluator;
import be.kdg.ipj3.chess.backend.domain.match.service.MoveValidator;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AiMoveHandlerTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private AiBotServiceFacade aiServiceFacade;

    @Mock
    private DomainEventPublisher eventPublisher;

    @Mock
    private MoveValidator moveValidator;

    @Mock
    private GameStatusEvaluator evaluator;

    @Mock
    private Match match;

    @Mock
    private Board board;

    @Mock
    private Move aiMove;

    @InjectMocks
    private AiMoveHandler aiMoveHandler;

    private MatchId matchId;
    private AiBotId aiBotId;

    @BeforeEach
    void setUp() {
        matchId = new MatchId(UUID.fromString("123e4567-e89b-12d3-a456-426614174000"));
        aiBotId = new AiBotId("ai-bot-1");
    }

    @Test
    void shouldProcessAiMoveSuccessfully_WhenHumanPlayerMakesValidMove() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));
        var aiPlayer = mock(Player.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(aiPlayer);
        when(aiPlayer.isHuman()).thenReturn(false);
        when(aiPlayer.getAiBotId()).thenReturn(aiBotId);
        when(match.getBoard()).thenReturn(board);
        when(aiServiceFacade.getBestMove(board, aiBotId)).thenReturn(aiMove);
        when(match.getId()).thenReturn(matchId);

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade).getBestMove(board, aiBotId);
        verify(match).makeAiMove(aiMove, moveValidator, evaluator);
        verify(eventPublisher).publishEvents(match);
        verify(matchRepository).save(match);
    }

    @Test
    void shouldProcessAiMoveSuccessfully_WhenMatchStarts() {
        // Given
        var event = new MatchStartedEvent(matchId);
        var aiPlayer = mock(Player.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(aiPlayer);
        when(aiPlayer.isHuman()).thenReturn(false);
        when(aiPlayer.getAiBotId()).thenReturn(aiBotId);
        when(match.getBoard()).thenReturn(board);
        when(aiServiceFacade.getBestMove(board, aiBotId)).thenReturn(aiMove);
        when(match.getId()).thenReturn(matchId);

        // When
        aiMoveHandler.onMatchStarted(event);

        // Then
        verify(aiServiceFacade).getBestMove(board, aiBotId);
        verify(match).makeAiMove(aiMove, moveValidator, evaluator);
        verify(eventPublisher).publishEvents(match);
        verify(matchRepository).save(match);
    }

    @Test
    void shouldRetryAndApplyMove_WhenAiReturnsIllegalMoveOnce() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));
        var aiPlayer = mock(Player.class);
        var validMove = mock(Move.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(aiPlayer);
        when(aiPlayer.isHuman()).thenReturn(false);
        when(aiPlayer.getAiBotId()).thenReturn(aiBotId);
        when(match.getBoard()).thenReturn(board);
        when(match.getId()).thenReturn(matchId);

        // First move is illegal, second is valid
        when(aiServiceFacade.getBestMove(board, aiBotId))
                .thenReturn(aiMove)
                .thenReturn(validMove);

        doThrow(new IllegalMoveException("Invalid move"))
                .doNothing()
                .when(match).makeAiMove(any(Move.class), eq(moveValidator), eq(evaluator));

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade, times(2)).getBestMove(board, aiBotId);
        verify(match, times(2)).makeAiMove(any(Move.class), eq(moveValidator), eq(evaluator));
        verify(match, never()).abort();
        verify(matchRepository).save(match);
    }

    @Test
    void shouldAbortMatch_WhenAiReturnsIllegalMoveThreeTimes() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));
        var aiPlayer = mock(Player.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(aiPlayer);
        when(aiPlayer.isHuman()).thenReturn(false);
        when(aiPlayer.getAiBotId()).thenReturn(aiBotId);
        when(match.getBoard()).thenReturn(board);
        when(match.getId()).thenReturn(matchId);
        when(aiServiceFacade.getBestMove(board, aiBotId)).thenReturn(aiMove);

        doThrow(new IllegalMoveException("Invalid move"))
                .when(match).makeAiMove(aiMove, moveValidator, evaluator);

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade, times(3)).getBestMove(board, aiBotId);
        verify(match, times(3)).makeAiMove(aiMove, moveValidator, evaluator);
        verify(match).abort();
        verify(eventPublisher).publishEvents(match);
        verify(matchRepository).save(match);
    }

    @Test
    void shouldAbortMatch_WhenAiServiceIsCompletelyUnreachable() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));
        var aiPlayer = mock(Player.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(aiPlayer);
        when(aiPlayer.isHuman()).thenReturn(false);
        when(aiPlayer.getAiBotId()).thenReturn(aiBotId);
        when(match.getBoard()).thenReturn(board);
        when(match.getId()).thenReturn(matchId);

        when(aiServiceFacade.getBestMove(board, aiBotId))
                .thenThrow(new ServiceUnavailableException("AI service down", null));

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade).getBestMove(board, aiBotId);
        verify(match, never()).makeAiMove(any(), any(), any());
        verify(match).abort();
        verify(eventPublisher).publishEvents(match);
        verify(matchRepository).save(match);
    }

    @Test
    void shouldSkipAiMove_WhenMatchIsNotOngoing() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(false);
        when(match.getId()).thenReturn(matchId);

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade, never()).getBestMove(any(), any());
        verify(match, never()).makeAiMove(any(), any(), any());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void shouldSkipAiMove_WhenNextPlayerIsHuman() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));
        var humanPlayer = mock(Player.class);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));
        when(match.isOngoing()).thenReturn(true);
        when(match.getNextToMovePlayer()).thenReturn(humanPlayer);
        when(humanPlayer.isHuman()).thenReturn(true);
        when(match.getId()).thenReturn(matchId);

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade, never()).getBestMove(any(), any());
        verify(match, never()).makeAiMove(any(), any(), any());
        verify(matchRepository, never()).save(any());
    }

    @Test
    void shouldSkipAiMove_WhenMatchNotFound() {
        // Given
        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));

        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        // When
        aiMoveHandler.onMoveMade(event);

        // Then
        verify(aiServiceFacade, never()).getBestMove(any(), any());
        verify(match, never()).makeAiMove(any(), any(), any());
        verify(matchRepository, never()).save(any());
    }

}