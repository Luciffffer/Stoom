package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStats;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStatsRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher.GameEventPublisher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementEvaluatorTest {

    @Mock
    private UserStatsRepository userStatsRepository;

    @Mock
    private GameEventPublisher gameEventPublisher;

    @Captor
    private ArgumentCaptor<AchievementUnlockedMessage> messageCaptor;

    @Captor
    private ArgumentCaptor<UserStats> statsCaptor;

    private AchievementEvaluator sut;

    private static final UUID TEST_USER_ID = UUID.fromString("c9b44fcb-47c6-4fc3-8bd2-445701d232c7");

    @BeforeEach
    void setUp() {
        sut = new AchievementEvaluator(userStatsRepository, gameEventPublisher);
    }

    // region First game win - should earn first-game and first-victory

    @Test
    void evaluateAndPublishAchievements_firstWin_publishesFirstGameAndFirstVictory() {
        // Arrange
        UserId userId = new UserId(TEST_USER_ID);
        given(userStatsRepository.findByUserId(userId)).willReturn(Optional.empty());

        // Act
        sut.evaluateAndPublishAchievements(userId, "win");

        // Assert - stats should be saved with 1 game and 1 win
        verify(userStatsRepository).save(statsCaptor.capture());
        UserStats savedStats = statsCaptor.getValue();
        assertThat(savedStats.getGamesPlayed()).isEqualTo(1);
        assertThat(savedStats.getWins()).isEqualTo(1);
        assertThat(savedStats.getDraws()).isEqualTo(0);

        // Assert - should publish feet-lover, first-game and first-victory
        verify(gameEventPublisher, times(3)).publishAchievementUnlocked(messageCaptor.capture());
        var messages = messageCaptor.getAllValues();
        assertThat(messages).extracting(AchievementUnlockedMessage::achievementId)
                .containsExactlyInAnyOrder("feet-lover", "first-game", "first-victory");
        assertThat(messages).allMatch(m -> m.userId().equals(TEST_USER_ID));
        assertThat(messages).allMatch(m -> m.gameId().equals("tictactoe"));
    }

    // endregion

    // region First draw - should earn first-game and first-draw

    @Test
    void evaluateAndPublishAchievements_firstDraw_publishesFirstGameAndFirstDraw() {
        // Arrange
        UserId userId = new UserId(TEST_USER_ID);
        given(userStatsRepository.findByUserId(userId)).willReturn(Optional.empty());

        // Act
        sut.evaluateAndPublishAchievements(userId, "draw");

        // Assert - stats should be saved with 1 game and 1 draw
        verify(userStatsRepository).save(statsCaptor.capture());
        UserStats savedStats = statsCaptor.getValue();
        assertThat(savedStats.getGamesPlayed()).isEqualTo(1);
        assertThat(savedStats.getWins()).isEqualTo(0);
        assertThat(savedStats.getDraws()).isEqualTo(1);

        // Assert - should publish feet-lover, first-game and first-draw
        verify(gameEventPublisher, times(3)).publishAchievementUnlocked(messageCaptor.capture());
        var messages = messageCaptor.getAllValues();
        assertThat(messages).extracting(AchievementUnlockedMessage::achievementId)
                .containsExactlyInAnyOrder("feet-lover", "first-game", "first-draw");
    }

    // endregion

    // region Lose - only increments games played

    @Test
    void evaluateAndPublishAchievements_firstLose_publishesOnlyFirstGame() {
        // Arrange
        UserId userId = new UserId(TEST_USER_ID);
        given(userStatsRepository.findByUserId(userId)).willReturn(Optional.empty());

        // Act
        sut.evaluateAndPublishAchievements(userId, "lose");

        // Assert - stats should be saved with 1 game, 0 wins, 0 draws
        verify(userStatsRepository).save(statsCaptor.capture());
        UserStats savedStats = statsCaptor.getValue();
        assertThat(savedStats.getGamesPlayed()).isEqualTo(1);
        assertThat(savedStats.getWins()).isEqualTo(0);
        assertThat(savedStats.getDraws()).isEqualTo(0);

        // Assert - should publish feet-lover and first-game
        verify(gameEventPublisher, times(2)).publishAchievementUnlocked(messageCaptor.capture());
        var messages = messageCaptor.getAllValues();
        assertThat(messages).extracting(AchievementUnlockedMessage::achievementId)
                .containsExactlyInAnyOrder("feet-lover", "first-game");
    }

    // endregion

    // region Existing stats - accumulates correctly

    @Test
    void evaluateAndPublishAchievements_existingStats_accumulatesAndPublishesAllEarned() {
        // Arrange - user already has 4 games, 4 wins
        UserId userId = new UserId(TEST_USER_ID);
        UserStats existingStats = new UserStats(userId, 4, 4, 0);
        given(userStatsRepository.findByUserId(userId)).willReturn(Optional.of(existingStats));

        // Act - 5th win
        sut.evaluateAndPublishAchievements(userId, "win");

        // Assert - stats should be 5 games, 5 wins
        verify(userStatsRepository).save(statsCaptor.capture());
        UserStats savedStats = statsCaptor.getValue();
        assertThat(savedStats.getGamesPlayed()).isEqualTo(5);
        assertThat(savedStats.getWins()).isEqualTo(5);

        // Assert - should publish all earned: feet-lover, first-game, rookie,
        // first-victory,
        // competitor
        verify(gameEventPublisher, times(5)).publishAchievementUnlocked(messageCaptor.capture());
        var messages = messageCaptor.getAllValues();
        assertThat(messages).extracting(AchievementUnlockedMessage::achievementId)
                .containsExactlyInAnyOrder("feet-lover", "first-game", "rookie", "first-victory", "competitor");
    }

    // endregion

    // region Message contains correct fields

    @Test
    void evaluateAndPublishAchievements_messageContainsCorrectFields() {
        // Arrange
        UserId userId = new UserId(TEST_USER_ID);
        given(userStatsRepository.findByUserId(userId)).willReturn(Optional.empty());

        // Act
        sut.evaluateAndPublishAchievements(userId, "win");

        // Assert
        verify(gameEventPublisher, atLeastOnce()).publishAchievementUnlocked(messageCaptor.capture());
        AchievementUnlockedMessage message = messageCaptor.getValue();

        assertThat(message.userId()).isEqualTo(TEST_USER_ID);
        assertThat(message.gameId()).isEqualTo("tictactoe");
        assertThat(message.unlockedAt()).isNotNull();
        assertThat(message.achievementId()).isNotBlank();
    }

    // endregion
}
