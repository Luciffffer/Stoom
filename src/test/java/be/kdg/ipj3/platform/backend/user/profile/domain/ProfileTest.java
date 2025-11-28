package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfileTest {

    @Test
    void shouldCreateDefaultProfile() {
        // Act
        Profile profile = Profile.create();

        // Assert
        assertNotNull(profile);
        assertEquals("", profile.getAvatarUrl());
        assertEquals("", profile.getBio());
        assertEquals(Visibility.PUBLIC, profile.getAchievementsVisibility());
        assertEquals(Visibility.PUBLIC, profile.getFavouritesVisibility());
    }

    @Test
    void shouldCreateProfileWithAvatarAndBio() {
        // Arrange
        String avatar = "https://github.com/jiri.png";
        String bio = "Hello there!";

        // Act
        Profile profile = Profile.create(avatar, bio);

        // Assert
        assertNotNull(profile);
        assertEquals(avatar, profile.getAvatarUrl());
        assertEquals(bio, profile.getBio());
        assertEquals(Visibility.PUBLIC, profile.getAchievementsVisibility());
        assertEquals(Visibility.PUBLIC, profile.getFavouritesVisibility());
    }

    @Test
    void shouldCreateFullProfileUsingConstructor() {
        // Arrange
        String avatar = "avatar.png";
        String bio = "Bio text";
        Visibility achievements = Visibility.PRIVATE;
        Visibility favourites = Visibility.FRIENDS;

        // Act
        Profile profile = new Profile(avatar, bio, achievements, favourites);

        // Assert
        assertNotNull(profile);
        assertEquals(avatar, profile.getAvatarUrl());
        assertEquals(bio, profile.getBio());
        assertEquals(achievements, profile.getAchievementsVisibility());
        assertEquals(favourites, profile.getFavouritesVisibility());
    }

    @Test
    void shouldAllowNullValuesInConstructor() {
        // Act
        Profile profile = new Profile(null, null, null, null);

        // Assert
        assertNull(profile.getAvatarUrl());
        assertNull(profile.getBio());
        assertNull(profile.getAchievementsVisibility());
        assertNull(profile.getFavouritesVisibility());
    }
}