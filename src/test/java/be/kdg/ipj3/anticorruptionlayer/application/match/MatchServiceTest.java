package be.kdg.ipj3.anticorruptionlayer.application.match;

import be.kdg.ipj3.anticorruptionlayer.application.applicationevents.AchievementUnlockedEvent;
import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.exception.NotFoundException;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.Achievement;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.AchievementId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistration;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationId;
import be.kdg.ipj3.anticorruptionlayer.domain.gameregistration.GameRegistrationRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.*;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages.GameEndedMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import org.springframework.test.util.ReflectionTestUtils;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
    private GameRegistrationRepository gameRegistrationRepository;

    @Mock
    private ApplicationEventPublisher applicationEventPublisher;

    @Mock
    private DomainEventPublisher domainEventPublisher;

    @InjectMocks
    private MatchService matchService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(matchService, "inactivityTimeoutMin", 30);
        ReflectionTestUtils.setField(matchService, "finishedGracePeriodSec", 30);
    }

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

    @Test
    void shouldPublishAchievementUnlockedEvent() {
        // Arrange
        UUID matchUuid = UUID.fromString("00000000-0000-0000-0000-000000000456");
        UUID playerUuid = UUID.fromString("00000000-0000-0000-0000-000000000123");
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        AchievementId achievementId = new AchievementId("FIRST_BLOOD");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        Match match = Match.start(matchId, List.of(userId));
        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        Achievement achievement = new Achievement(achievementId, "First Blood", "Desc", "icon");
        GameRegistration registration = new GameRegistration(new GameRegistrationId(UUID.randomUUID()), List.of(achievement), new Timestamp(System.currentTimeMillis()), "pic");
        given(gameRegistrationRepository.findAll()).willReturn(List.of(registration));

        // Act
        matchService.unlockAchievement(
                matchId,
                userId,
                achievementId,
                timestamp
        );

        // Assert
        ArgumentCaptor<AchievementUnlockedEvent> captor = ArgumentCaptor.forClass(AchievementUnlockedEvent.class);
        verify(applicationEventPublisher).publishEvent(captor.capture());
        AchievementUnlockedEvent event = captor.getValue();

        assertEquals(achievementId, event.achievementId());
        assertEquals(userId, event.userId());
        assertEquals(timestamp, event.unlockedAt());
    }

    @Test
    void shouldPublishAchievementUnlockedEventWhenMatchIsFinished() {
        // Arrange
        UUID matchUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        UUID otherPlayerUuid = UUID.randomUUID();
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        UserId otherUserId = new UserId(otherPlayerUuid);
        AchievementId achievementId = new AchievementId("WINNER_WINNER_CHICKEN_DINNER");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        Match match = Match.start(matchId, List.of(userId, otherUserId));
        match.updatePlayers(userId, otherUserId);
        match.win(userId);
        assertEquals(MatchStatus.FINISHED, match.getStatus());

        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        Achievement achievement = new Achievement(achievementId, "Winner Winner", "Desc", "icon");
        GameRegistration registration = new GameRegistration(new GameRegistrationId(UUID.randomUUID()), List.of(achievement), new Timestamp(System.currentTimeMillis()), "pic");
        given(gameRegistrationRepository.findAll()).willReturn(List.of(registration));

        // Act
        matchService.unlockAchievement(
                matchId,
                userId,
                achievementId,
                timestamp
        );

        // Assert
        ArgumentCaptor<AchievementUnlockedEvent> captor = ArgumentCaptor.forClass(AchievementUnlockedEvent.class);
        verify(applicationEventPublisher).publishEvent(captor.capture());
        AchievementUnlockedEvent event = captor.getValue();

        assertEquals(achievementId, event.achievementId());
        assertEquals(userId, event.userId());
        assertEquals(timestamp, event.unlockedAt());
    }

    @Test
    void shouldThrowIllegalStateExceptionWhenMatchFinishedTooLongAgo() {
        // Arrange
        UUID matchUuid = UUID.randomUUID();
        UUID playerUuid = UUID.randomUUID();
        UUID otherPlayerUuid = UUID.randomUUID();
        MatchId matchId = new MatchId(matchUuid);
        UserId userId = new UserId(playerUuid);
        UserId otherUserId = new UserId(otherPlayerUuid);
        AchievementId achievementId = new AchievementId("OLD_ACHIEVEMENT");
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // Create a match that ended 60 seconds ago (outside of 30s grace period)
        Instant sixtySecondsAgo = Instant.now().minus(60, ChronoUnit.SECONDS);
        Match match = new Match(
                matchId,
                MatchStatus.FINISHED,
                MatchResult.winner(Color.WHITE),
                sixtySecondsAgo.minus(10, ChronoUnit.MINUTES),
                sixtySecondsAgo,
                sixtySecondsAgo,
                List.of(userId, otherUserId),
                userId,
                otherUserId
        );

        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        // Act & Assert
        assertThrows(IllegalStateException.class, () ->
                matchService.unlockAchievement(
                        matchId,
                        userId,
                        achievementId,
                        timestamp
                )
        );

        verify(applicationEventPublisher, never()).publishEvent(any());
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

        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    @Test
    void shouldFinishMatchSuccessfullyOnCheckmate() {
        // Arrange
        UserId whitePlayerId = new UserId(UUID.fromString("00000000-0000-0000-0000-000000000123")); // user-123
        UserId blackPlayerId = new UserId(UUID.fromString("00000000-0000-0000-0000-000000000456")); // user-456
        MatchId matchId = new MatchId(UUID.fromString("00000000-0000-0000-0000-000000000789")); // match-789

        Match match = spy(Match.start(matchId, List.of(whitePlayerId, blackPlayerId)));
        match.updatePlayers(whitePlayerId, blackPlayerId);
        
        given(matchRepository.findById(matchId)).willReturn(Optional.of(match));

        GameEndedMessage.Winner winner = GameEndedMessage.Winner.WHITE;
        GameEndedMessage.EndReason endReason = GameEndedMessage.EndReason.CHECKMATE;
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // Act
        matchService.finishMatch(matchId, whitePlayerId, blackPlayerId, endReason, winner, timestamp);

        // Assert
        assertEquals(MatchStatus.FINISHED, match.getStatus());
        assertNotNull(match.getResult());
        assertEquals(Color.WHITE, match.getResult().winner());
        verify(matchRepository).save(match);
        verify(domainEventPublisher).publishEvents(match);
    }

    @Test
    void shouldThrowNotFoundExceptionWhenFinishingNonExistentMatch() {
        // Arrange
        MatchId matchId = new MatchId(UUID.fromString("00000000-0000-0000-0000-000000000000")); // match-000
        given(matchRepository.findById(matchId)).willReturn(Optional.empty());

        UserId whitePlayerId = new UserId(UUID.randomUUID());
        UserId blackPlayerId = new UserId(UUID.randomUUID());
        GameEndedMessage.Winner winner = GameEndedMessage.Winner.WHITE;
        GameEndedMessage.EndReason endReason = GameEndedMessage.EndReason.CHECKMATE;
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        // Act & Assert
        assertThrows(NotFoundException.class, () ->
                matchService.finishMatch(matchId, whitePlayerId, blackPlayerId, endReason, winner, timestamp)
        );

        verify(matchRepository, never()).save(any());
        verify(domainEventPublisher, never()).publishEvents(any());
    }

    @Test
    void shouldTimeoutInactiveMatches() {
        // Arrange
        UserId whitePlayer = new UserId(UUID.randomUUID());
        UserId blackPlayer = new UserId(UUID.randomUUID());

        MatchId timeoutId = new MatchId(UUID.randomUUID());
        Instant fortyMinsAgo = Instant.now().minus(40, ChronoUnit.MINUTES);
        Match timeoutMatch = new Match(
                timeoutId,
                MatchStatus.IN_PROGRESS,
                null,
                fortyMinsAgo,
                fortyMinsAgo,
                null,
                List.of(whitePlayer, blackPlayer),
                whitePlayer,
                blackPlayer
        );

        MatchId activeId = new MatchId(UUID.randomUUID());
        Instant tenMinsAgo = Instant.now().minus(10, ChronoUnit.MINUTES);
        Match activeMatch = new Match(
                activeId,
                MatchStatus.IN_PROGRESS,
                null,
                tenMinsAgo,
                tenMinsAgo,
                null,
                List.of(whitePlayer, blackPlayer),
                whitePlayer,
                blackPlayer
        );

        given(matchRepository.findAllByStatus(MatchStatus.IN_PROGRESS))
                .willReturn(List.of(timeoutMatch, activeMatch));

        // Act
        matchService.processTimeouts();

        // Assert
        assertEquals(MatchStatus.ABORTED, timeoutMatch.getStatus(), "Inactive match should be aborted");
        assertEquals(MatchStatus.IN_PROGRESS, activeMatch.getStatus(), "Recent match should remain in progress");

        verify(matchRepository, times(1)).save(timeoutMatch);
        verify(domainEventPublisher, times(1)).publishEvents(timeoutMatch);
        verify(matchRepository, never()).save(activeMatch);
    }
}
