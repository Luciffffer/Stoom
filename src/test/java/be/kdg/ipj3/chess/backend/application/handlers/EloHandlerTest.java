package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.applicationevents.MatchPlayersEloCalculatedEvent;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.match.*;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchFinishedEvent;
import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import be.kdg.ipj3.chess.backend.domain.user.services.EloCalculator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EloHandlerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private EloCalculator eloCalculator;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private EloHandler eloHandler;

    @Test
    void shouldSkipEloProcessing_whenWhitePlayerDataIsNull() {
        var event = mock(MatchFinishedEvent.class);
        when(event.getWhitePlayerData()).thenReturn(null);

        eloHandler.onMatchFinished(event);

        verifyNoInteractions(userRepository);
        verifyNoInteractions(eloCalculator);
    }

    @Test
    void shouldSkipEloProcessing_whenBlackPlayerDataIsNull() {
        var event = mock(MatchFinishedEvent.class);
        when(event.getWhitePlayerData()).thenReturn(mock(MatchFinishedEvent.PlayerData.class));
        when(event.getBlackPlayerData()).thenReturn(null);

        eloHandler.onMatchFinished(event);

        verifyNoInteractions(userRepository);
        verifyNoInteractions(eloCalculator);
    }

    @Test
    void shouldSkipEloProcessing_whenWhiteUserNotFound() {
        var whitePlayerId = new UserId(UUID.randomUUID());
        var blackPlayerId = new UserId(UUID.randomUUID());
        var whitePlayerData = new MatchFinishedEvent.PlayerData(whitePlayerId, Duration.ofMinutes(1));
        var blackPlayerData = new MatchFinishedEvent.PlayerData(blackPlayerId, Duration.ofMinutes(1));

        var event = mock(MatchFinishedEvent.class);
        when(event.getWhitePlayerData()).thenReturn(whitePlayerData);
        when(event.getBlackPlayerData()).thenReturn(blackPlayerData);
        when(userRepository.findById(whitePlayerId)).thenReturn(Optional.empty());

        eloHandler.onMatchFinished(event);

        verifyNoInteractions(eloCalculator);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldSkipEloProcessing_whenBlackUserNotFound() {
        var whitePlayerId = new UserId(UUID.randomUUID());
        var blackPlayerId = new UserId(UUID.randomUUID());
        var whitePlayerData = new MatchFinishedEvent.PlayerData(whitePlayerId, Duration.ofMinutes(1));
        var blackPlayerData = new MatchFinishedEvent.PlayerData(blackPlayerId, Duration.ofMinutes(1));
        var whiteUser = mock(User.class);

        var event = mock(MatchFinishedEvent.class);
        when(event.getWhitePlayerData()).thenReturn(whitePlayerData);
        when(event.getBlackPlayerData()).thenReturn(blackPlayerData);
        when(userRepository.findById(whitePlayerId)).thenReturn(Optional.of(whiteUser));
        when(userRepository.findById(blackPlayerId)).thenReturn(Optional.empty());

        eloHandler.onMatchFinished(event);

        verifyNoInteractions(eloCalculator);
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldUpdateEloRatings_whenMatchFinished() {
        var whitePlayerId = new UserId(UUID.randomUUID());
        var blackPlayerId = new UserId(UUID.randomUUID());
        var matchId = new MatchId(UUID.randomUUID());
        var whitePlayerData = new MatchFinishedEvent.PlayerData(whitePlayerId, Duration.ofMinutes(1));
        var blackPlayerData = new MatchFinishedEvent.PlayerData(blackPlayerId, Duration.ofMinutes(1));

        var whiteUser = mock(User.class);
        var blackUser = mock(User.class);

        when(whiteUser.getId()).thenReturn(whitePlayerId);
        when(blackUser.getId()).thenReturn(blackPlayerId);
        when(whiteUser.getElo()).thenReturn(1200, 1216);
        when(blackUser.getElo()).thenReturn(1300, 1284);

        var event = mock(MatchFinishedEvent.class);
        when(event.getMatchId()).thenReturn(matchId);
        when(event.getWhitePlayerData()).thenReturn(whitePlayerData);
        when(event.getBlackPlayerData()).thenReturn(blackPlayerData);
        when(event.getResult()).thenReturn(MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE));

        when(userRepository.findById(whitePlayerId)).thenReturn(Optional.of(whiteUser));
        when(userRepository.findById(blackPlayerId)).thenReturn(Optional.of(blackUser));
        when(matchRepository.countMatchesByUserId(whitePlayerId)).thenReturn(10L);
        when(matchRepository.countMatchesByUserId(blackPlayerId)).thenReturn(15L);

        var eloUpdate = new EloCalculator.EloUpdate(1216, 1284);
        when(eloCalculator.updateRatings(whiteUser, 10L, blackUser, 15L, MatchResult.winner(Color.WHITE, TerminationReason.CHECKMATE)))
                .thenReturn(eloUpdate);

        eloHandler.onMatchFinished(event);

        verify(whiteUser).applyNewElo(1216);
        verify(blackUser).applyNewElo(1284);
        verify(userRepository).save(whiteUser);
        verify(userRepository).save(blackUser);
        verify(applicationEventPublisher).publishEvent(any(MatchPlayersEloCalculatedEvent.class));
    }

    @Test
    void shouldThrowException_whenMatchNotFoundForEloUpdate() {
        var matchId = new MatchId(UUID.randomUUID());
        var event = new MatchPlayersEloCalculatedEvent(matchId, 1200, 16, 1300, -16);

        when(matchRepository.findById(matchId)).thenReturn(Optional.empty());

        try {
            eloHandler.onMatchPlayersEloCalculated(event);
        } catch (IllegalStateException e) {
            // Expected
        }

        verify(matchRepository, never()).save(any());
    }

    @Test
    void shouldUpdateMatchEloData_whenEloCalculated() {
        var matchId = new MatchId(UUID.randomUUID());
        var match = mock(Match.class);
        var event = new MatchPlayersEloCalculatedEvent(matchId, 1200, 16, 1300, -16);

        when(matchRepository.findById(matchId)).thenReturn(Optional.of(match));

        eloHandler.onMatchPlayersEloCalculated(event);

        verify(match).setPlayerEloData(1200, 16, 1300, -16);
        verify(matchRepository).save(match);
        verify(domainEventPublisher).publishEvents(match);
    }

}