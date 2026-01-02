package be.kdg.ipj3.anticorruptionlayer.application.match;

import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.NotFoundException;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.*;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceTest {

    @Mock
    private MatchRepository matchRepository;

    @Mock
    private GameEventPublisher gameEventPublisher;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private MatchService matchService;
// ...
    @Test
    void shouldSaveAndPublishEventsWhenUpdatingMatch() {
        // Arrange
        MatchId matchId = MatchId.create();
        UserId alice = new UserId(UUID.randomUUID());
        UserId bob = new UserId(UUID.randomUUID());
        Match match = Match.start(matchId, List.of(alice, bob));
        
        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));
        Timestamp now = new Timestamp(System.currentTimeMillis());

        // Act
        matchService.updateMatch(matchId, alice, bob, now);

        // Assert
        verify(matchRepository).save(match);
        verify(domainEventPublisher).publishEvents(match);
        assertEquals(alice, match.getWhitePlayerId());
        assertEquals(bob, match.getBlackPlayerId());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUpdatingNonExistentMatch() {
        // Arrange
        MatchId matchId = MatchId.create();
        given(matchRepository.findById(matchId)).willReturn(Optional.empty());

        // Act & Assert
        assertThrows(NotFoundException.class, () -> 
            matchService.updateMatch(matchId, new UserId(UUID.randomUUID()), new UserId(UUID.randomUUID()), new Timestamp(System.currentTimeMillis()))
        );
    }

    private final String gameId = "game-789";

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(matchService, "gameId", gameId);
    }

    @Test
    void shouldPublishAchievementUnlockedMessage() {
        // Arrange
        UUID matchUuid = UUID.fromString("00000000-0000-0000-0000-000000000456");
        UUID playerUuid = UUID.fromString("00000000-0000-0000-0000-000000000123");
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        AchievementId achievementId = new AchievementId("FIRST_BLOOD");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        Match match = Match.start(matchId, List.of(userId));
        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        // Act
        matchService.unlockAchievement(
                matchId,
                userId,
                achievementId,
                timestamp
        );

        // Assert
        ArgumentCaptor<AchievementUnlockedMessage> captor = ArgumentCaptor.forClass(AchievementUnlockedMessage.class);
        verify(gameEventPublisher).publishAchievementUnlocked(captor.capture());
        AchievementUnlockedMessage message = captor.getValue();

        assertEquals(achievementId.value(), message.achievementId());
        assertEquals(userId.value(), message.userId());
        assertEquals(gameId, message.gameId());
    }

    @Test
    void shouldThrowNotFoundExceptionWhenUnlockingAchievementForPlayerNotInMatch() {
        // Arrange
        UUID matchUuid = UUID.fromString("00000000-0000-0000-0000-000000000456");
        UUID playerUuid = UUID.fromString("00000000-0000-0000-0000-000000000999");
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        AchievementId achievementId = new AchievementId("FIRST_BLOOD");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // Match exists but has different players
        Match match = Match.start(matchId, List.of(new UserId(UUID.randomUUID())));
        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        // Act & Assert
        assertThrows(NotFoundException.class, () ->
                matchService.unlockAchievement(
                        matchId,
                        userId,
                        achievementId,
                        timestamp
                )
        );

        verify(gameEventPublisher, never()).publishAchievementUnlocked(any());
    }
}
