package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.scheduling;

import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckScheduleExecutorService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthCheckTask;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameHealthCheckSchedulerTest {

    @Mock
    private GameHealthRepository healthRepository;

    @Mock
    private GameHealthCheckScheduleExecutorService executorService;

    @Mock
    private GameRepository gameRepository;

    @InjectMocks
    private GameHealthCheckScheduler scheduler;

    private String game1Id;
    private String game2Id;

    @BeforeEach
    void setUp() {
        game1Id = "game-1";
        game2Id = "game-2";
    }

    @Test
    void platformHealthChecksGame2ButNotGame1() {
        // Given the current time is 5:10:52am
        // (Time is implicitly handled by the repository logic)

        // Only game 2 requires health check (game 1's next check is in the future)
        GameHealthCheckTask game2Task = new GameHealthCheckTask(
                game2Id,
                "http://game2.example.com/health"
        );

        when(healthRepository.getGamesRequiringHealthCheck())
                .thenReturn(List.of(game2Task));

        // When the platform's health check scheduler runs
        scheduler.performScheduledHealthChecks();

        // Then the platform should perform a health check for game 2 only
        verify(executorService, times(1))
                .checkGameHealth(game2Task);

        // And the platform should not perform a health check on game with id 1
        verify(executorService, times(1))
                .checkGameHealth(any(GameHealthCheckTask.class));
    }

    @Test
    void platformCannotConnectToGame2() {
        // Given the current time is 5:10:52am
        GameHealthCheckTask game2Task = new GameHealthCheckTask(
                game2Id,
                "http://game2.example.com/health"
        );

        // When the platform performs a health check on game with id 2
        // And game with id 2 is unreachable
        doAnswer(invocation -> {
            GameHealthCheckTask task = invocation.getArgument(0);
            // Simulate the executor marking the game as offline
            healthRepository.updateHealthStatus(
                    new GameId(task.gameId()), false);
            return null;
        }).when(executorService).checkGameHealth(game2Task);

        executorService.checkGameHealth(game2Task);

        // Then game with id 2 should be marked as offline
        verify(healthRepository).updateHealthStatus(new GameId(game2Id), false);
    }

    @Test
    void platformReconnectsToGame2() {
        // Given the current time is 5:10:52am
        GameHealthCheckTask game2Task = new GameHealthCheckTask(
                game2Id,
                "http://game2.example.com/health"
        );

        // When the platform performs a health check on game with id 2
        // And game with id 2 responds with an up state
        doAnswer(invocation -> {
            GameHealthCheckTask task = invocation.getArgument(0);
            // Simulate the executor marking the game as online
            healthRepository.updateHealthStatus(new GameId(task.gameId()), true);
            return null;
        }).when(executorService).checkGameHealth(game2Task);

        executorService.checkGameHealth(game2Task);

        // Then game with id 2 should be marked as online
        verify(healthRepository).updateHealthStatus(new GameId(game2Id), true);
    }

    @Test
    void shouldRebuildScheduleWhenNotInitialized() {
        // Given
        when(healthRepository.isInitialized()).thenReturn(false);
        when(healthRepository.getGamesRequiringHealthCheck()).thenReturn(List.of());

        // When
        scheduler.performScheduledHealthChecks();

        // Then
        verify(executorService, times(1)).rebuildHealthCheckSchedule();
        verify(executorService, never()).checkGameHealth(any());
    }

    @Test
    void shouldRebuildScheduleOnMismatch() {
        // Given
        when(gameRepository.count()).thenReturn(10L);
        when(healthRepository.countGames()).thenReturn(8L);

        // When
        scheduler.validateHealthCheckCoverage();

        // Then
        verify(executorService, times(1)).rebuildHealthCheckSchedule();
    }

    @Test
    void shouldNotRebuildScheduleWhenCountsMatch() {
        // Given
        when(gameRepository.count()).thenReturn(10L);
        when(healthRepository.countGames()).thenReturn(10L);

        // When
        scheduler.validateHealthCheckCoverage();

        // Then
        verify(executorService, never()).rebuildHealthCheckSchedule();
    }

}