package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.applicationevents.MatchTimeoutDetectedEvent;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.match.*;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.timeout.TimeOutScheduler;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class TimeOutHandlerTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private TimeOutScheduler timeOutScheduler;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private TimeOutHandler timeOutHandler;

    @Test
    void handleTimeOutDetected_abandonment_whenNoMoveMade() {
        // Given
        var matchId = MatchId.create();
        var match = mock(Match.class);
        when(match.getId()).thenReturn(matchId);
        when(match.isOngoing()).thenReturn(true);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        // When
        timeOutHandler.handleTimeOutDetected(new MatchTimeoutDetectedEvent(matchId));

        // Then
        verify(match).handleTimeout();
        verify(matchRepository).save(match);
        verify(timeOutScheduler).cancel(matchId);
    }

    @Test
    void handleMove_schedulesTimeout_whenMatchExists() {
        // Given
        var matchId = MatchId.create();
        var match = mock(Match.class);
        var nextTimeout = Instant.now().plusSeconds(300);

        when(match.getId()).thenReturn(matchId);
        when(match.calculateNextTimeOut()).thenReturn(nextTimeout);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));

        // When
        timeOutHandler.handleMove(event);

        // Then
        verify(matchRepository).findById(matchId);
        verify(match).calculateNextTimeOut();
        verify(timeOutScheduler).schedule(argThat(timeout ->
                timeout.matchId().equals(matchId) &&
                        timeout.timeOutAt().equals(nextTimeout)
        ));
    }

    @Test
    void handleMove_doesNotSchedule_whenMatchNotFound() {
        // Given
        var matchId = MatchId.create();
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));

        // When
        timeOutHandler.handleMove(event);

        // Then
        verify(matchRepository).findById(matchId);
        verifyNoInteractions(timeOutScheduler);
    }

    @Test
    void handleMove_cancelsTimeout_whenNoNextTimeoutCalculated() {
        // Given
        var matchId = MatchId.create();
        var match = mock(Match.class);

        when(match.getId()).thenReturn(matchId);
        when(match.calculateNextTimeOut()).thenReturn(null);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        var event = new MoveMadeEvent(matchId, mock(MoveRecord.class), new UserId(UUID.randomUUID()));

        // When
        timeOutHandler.handleMove(event);

        // Then
        verify(timeOutScheduler).cancel(matchId);
        verify(timeOutScheduler, never()).schedule(any());
    }

    @Test
    void handleMatchStarted_schedulesTimeout_whenMatchExists() {
        // Given
        var matchId = MatchId.create();
        var match = mock(Match.class);
        var nextTimeout = Instant.now().plusSeconds(30);

        when(match.getId()).thenReturn(matchId);
        when(match.calculateNextTimeOut()).thenReturn(nextTimeout);
        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        var event = new MatchStartedEvent(matchId);

        // When
        timeOutHandler.handleMatchStarted(event);

        // Then
        verify(matchRepository).findById(matchId);
        verify(match).calculateNextTimeOut();
        verify(timeOutScheduler).schedule(argThat(timeout ->
                timeout.matchId().equals(matchId) &&
                        timeout.timeOutAt().equals(nextTimeout)
        ));
    }

    @Test
    void handleMatchStarted_doesNotSchedule_whenMatchNotFound() {
        // Given
        var matchId = MatchId.create();
        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        var event = new MatchStartedEvent(matchId);

        // When
        timeOutHandler.handleMatchStarted(event);

        // Then
        verify(matchRepository).findById(matchId);
        verifyNoInteractions(timeOutScheduler);
    }

}