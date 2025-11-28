package be.kdg.ipj3.tictactoe.backend.application;

import static org.junit.jupiter.api.Assertions.*;

import be.kdg.ipj3.tictactoe.backend.domain.achievement.Achievement;
import be.kdg.ipj3.tictactoe.backend.domain.achievement.AchievementRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AchievementServiceTest {

    @Mock
    private AchievementRepository achievementRepository;

    @InjectMocks
    private AchievementService sut;

    // region getAllAchievements

    @Test
    void getAllAchievementsShouldReturnAllAchievementsFromRepository() {
        // Arrange
        Achievement achievement1 = new Achievement(
                "win-1-match",
                "Win 1 Match",
                "Win your first game of TicTacToe.",
                "test.png"
        );
        Achievement achievement2 = new Achievement(
                "win-5-matches",
                "Win 5 Matches",
                "Win five games of TicTacToe.",
                "test2.png"
        );

        List<Achievement> expectedAchievements = List.of(achievement1, achievement2);

        given(achievementRepository.findAll())
                .willReturn(expectedAchievements);

        // Act
        List<Achievement> result = sut.getAllAchievements();

        // Assert
        assertThat(result)
                .hasSize(2)
                .containsExactlyInAnyOrder(achievement1, achievement2);
        verify(achievementRepository).findAll();
    }

    @Test
    void getAllAchievementsShouldReturnEmptyListWhenNoAchievementsExist() {
        // Arrange
        given(achievementRepository.findAll())
                .willReturn(List.of());

        // Act
        List<Achievement> result = sut.getAllAchievements();

        // Assert
        assertThat(result).isEmpty();
        verify(achievementRepository).findAll();
    }

    // endregion
}