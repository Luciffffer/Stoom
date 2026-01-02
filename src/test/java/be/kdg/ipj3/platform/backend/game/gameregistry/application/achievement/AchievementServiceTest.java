package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.AchievementNotInGameException;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import be.kdg.ipj3.platform.backend.user.internalapi.events.AddTokensToUserEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {

    @Mock private AchievementAssignmentRepository achievementAssignmentRepository;
    @Mock private UserApi userApi;
    @Mock private GameRegistryService gameRegistryService;
    @Mock private ApplicationEventPublisher applicationEventPublisher;

    @InjectMocks private AchievementService sut;

    private AchievementId achievementId;
    private GameId gameId;
    private UserId userId;
    private LocalDateTime now;

    @BeforeEach
    void setup() {
        achievementId = new AchievementId("achievement");
        gameId = new GameId("game-123");
        userId = UserId.create();
        now = LocalDateTime.now();
    }

    // region assignAchievement

    @Test
    void assignAchievementShouldCreateNewAssignmentWhenValid() {
        // Arrange
        Achievement achievement = new Achievement(achievementId, "Test Achievement", "desc", "icon");
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of(achievement));
        given(gameRegistryService.getById(gameId)).willReturn(game);

        // return empty: no previous assignment
        given(achievementAssignmentRepository
                .findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId))
                .willReturn(Optional.empty());

        // Act
        AchievementAssignment result = sut.assignAchievement(achievementId, gameId, userId, now);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getAchievementId()).isEqualTo(achievementId);
        assertThat(result.getUserId()).isEqualTo(userId);
        assertThat(result.getUnlockedAt()).isEqualTo(now);

        verify(userApi).getUserById(userId.id());
        verify(achievementAssignmentRepository).save(result);
    }

    @Test
    void assignAchievementShouldReturnExistingAssignmentWhenAlreadyAssigned() {
        // Arrange
        Achievement achievement = new Achievement(achievementId, "Test", "desc", "icon");
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of(achievement));
        given(gameRegistryService.getById(gameId)).willReturn(game);

        AchievementAssignment existing = new AchievementAssignment(
                achievementId, gameId, userId, now.minusDays(1)
        );
        given(achievementAssignmentRepository
                .findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId))
                .willReturn(Optional.of(existing));

        // Act
        AchievementAssignment result = sut.assignAchievement(achievementId, gameId, userId, now);

        // Assert
        assertThat(result).isSameAs(existing);
        verify(achievementAssignmentRepository, never())
                .save(any());
    }

    @Test
    void assignAchievementShouldThrowWhenAchievementNotInGame() {
        // Arrange
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of()); // no achievements
        given(gameRegistryService.getById(gameId)).willReturn(game);

        // Act + Assert
        assertThatThrownBy(() ->
                sut.assignAchievement(achievementId, gameId, userId, now)
        ).isInstanceOf(AchievementNotInGameException.class);

        verify(achievementAssignmentRepository, never()).save(any());
    }

    @Test
    void assignAchievementShouldVerifyUserExists() {
        // Arrange
        Achievement achievement = new Achievement(achievementId, "Test Achievement", "desc", "icon");
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of(achievement));
        given(gameRegistryService.getById(gameId)).willReturn(game);

        given(achievementAssignmentRepository
                .findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId))
                .willReturn(Optional.empty());

        // Act
        sut.assignAchievement(achievementId, gameId, userId, now);

        // Assert
        verify(userApi).getUserById(userId.id());
    }

    @Test
    void assignAchievementShouldPublishAddTokensEventWhenNewAssignment() {
        // Arrange
        Achievement achievement = new Achievement(achievementId, "Test Achievement", "desc", "icon");
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of(achievement));
        given(gameRegistryService.getById(gameId)).willReturn(game);

        given(achievementAssignmentRepository
                .findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId))
                .willReturn(Optional.empty());

        // Act
        sut.assignAchievement(achievementId, gameId, userId, now);

        // Assert
        verify(applicationEventPublisher).publishEvent(any(AddTokensToUserEvent.class));
    }

    @Test
    void assignAchievementShouldNotPublishEventWhenAssignmentAlreadyExists() {
        // Arrange
        Achievement achievement = new Achievement(achievementId, "Test", "desc", "icon");
        Game game = mock(Game.class);
        given(game.getAchievements()).willReturn(List.of(achievement));
        given(gameRegistryService.getById(gameId)).willReturn(game);

        AchievementAssignment existing = new AchievementAssignment(
                achievementId, gameId, userId, now.minusDays(1)
        );
        given(achievementAssignmentRepository
                .findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId))
                .willReturn(Optional.of(existing));

        // Act
        sut.assignAchievement(achievementId, gameId, userId, now);

        // Assert
        verify(applicationEventPublisher, never()).publishEvent(any());
    }

    // endregion
}