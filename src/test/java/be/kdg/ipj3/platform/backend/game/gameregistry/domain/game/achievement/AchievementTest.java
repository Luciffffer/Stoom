package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AchievementTest {

    @Test
    void shouldCreateAchievementWithValidData() {
        AchievementId id = new AchievementId("achievement");
        Achievement achievement = new Achievement(
                id,
                "First Victory",
                "Win your first game",
                "/icons/first-victory.png"
        );

        assertEquals(id, achievement.id());
        assertEquals("First Victory", achievement.name());
        assertEquals("Win your first game", achievement.description());
        assertEquals("/icons/first-victory.png", achievement.iconPath());
    }

    @Test
    void shouldThrowExceptionWhenNameIsNull() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, null, "Description", "/icons/icon.png")
        );
    }

    @Test
    void shouldThrowExceptionWhenNameIsBlank() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, "   ", "Description", "/icons/icon.png")
        );
    }

    @Test
    void shouldThrowExceptionWhenDescriptionIsNull() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, "Achievement", null, "/icons/icon.png")
        );
    }

    @Test
    void shouldThrowExceptionWhenDescriptionIsBlank() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, "Achievement", "", "/icons/icon.png")
        );
    }

    @Test
    void shouldThrowExceptionWhenIconPathIsNull() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, "Achievement", "Description", null)
        );
    }

    @Test
    void shouldThrowExceptionWhenIconPathIsBlank() {
        AchievementId id = new AchievementId("achievement");

        assertThrows(IllegalArgumentException.class, () ->
                new Achievement(id, "Achievement", "Description", "")
        );
    }

}