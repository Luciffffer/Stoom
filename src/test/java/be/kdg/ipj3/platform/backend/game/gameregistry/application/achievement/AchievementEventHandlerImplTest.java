package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementEventHandlerImplTest {

    @Mock private AchievementService achievementService;

    @InjectMocks private AchievementEventHandlerImpl sut;

    private AchievementUnlockedMessage message;

    @BeforeEach
    void setup() {
        message = new AchievementUnlockedMessage(
                "achv-123",
                UUID.randomUUID(),
                "game-456",
                LocalDateTime.now()
        );
    }

    // region handleAchievementUnlocked

    @Test
    void handleAchievementUnlockedShouldDelegateToAchievementService() {
        // Act
        sut.handleAchievementUnlocked(message);

        // Assert
        verify(achievementService).assignAchievement(
                new AchievementId(message.achievementId()),
                new GameId(message.gameId()),
                new UserId(message.userId()),
                message.unlockedAt()
        );
    }

    @Test
    void handleAchievementUnlockedShouldWrapExceptionInAmqpRejectAndDontRequeueException() {
        // Arrange
        RuntimeException failure = new RuntimeException("boom");

        doThrow(failure).when(achievementService).assignAchievement(
                any(AchievementId.class),
                any(GameId.class),
                any(UserId.class),
                any(LocalDateTime.class)
        );

        // Act + Assert
        assertThatThrownBy(() -> sut.handleAchievementUnlocked(message))
                .isInstanceOf(AmqpRejectAndDontRequeueException.class)
                .hasCause(failure);

        verify(achievementService).assignAchievement(
                new AchievementId(message.achievementId()),
                new GameId(message.gameId()),
                new UserId(message.userId()),
                message.unlockedAt()
        );
    }

    // endregion
}
