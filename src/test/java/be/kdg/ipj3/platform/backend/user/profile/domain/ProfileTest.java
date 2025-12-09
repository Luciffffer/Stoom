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
        assertEquals("", profile.getAvatarPath());
        assertEquals("", profile.getBio());
        assertEquals(Visibility.PUBLIC, profile.getAchievementsVisibility());
        assertEquals(Visibility.PUBLIC, profile.getFavouritesVisibility());
    }

    @Test
    void shouldCreateProfileWithAvatarAndBio() {
        // Arrange
        String avatar = "https://github.com/jiri.png";
        String bio = "Hello there!";
        String bannerUrl = "test.png";

        // Act
        Profile profile = Profile.create(avatar, bio, bannerUrl);

        // Assert
        assertNotNull(profile);
        assertEquals(avatar, profile.getAvatarPath());
        assertEquals(bio, profile.getBio());
        assertEquals(bannerUrl, profile.getBannerPath());
        assertEquals(Visibility.PUBLIC, profile.getAchievementsVisibility());
        assertEquals(Visibility.PUBLIC, profile.getFavouritesVisibility());

    }

    @Test
    void shouldCreateFullProfileUsingConstructor() {
        // Arrange
        String avatar = "avatar.png";
        String bio = "Bio text";
        String bannerUrl = "test.png";
        Visibility achievements = Visibility.PRIVATE;
        Visibility favourites = Visibility.FRIENDS;

        // Act
        Profile profile = new Profile(avatar, bio, bannerUrl, achievements, favourites);

        // Assert
        assertNotNull(profile);
        assertEquals(avatar, profile.getAvatarPath());
        assertEquals(bio, profile.getBio());
        assertEquals(bannerUrl, profile.getBannerPath());
        assertEquals(achievements, profile.getAchievementsVisibility());
        assertEquals(favourites, profile.getFavouritesVisibility());
    }

    @Test
    void shouldAllowNullValuesInConstructor() {
        // Act
        Profile profile = new Profile(null, null,null, null, null);

        // Assert
        assertNull(profile.getAvatarPath());
        assertNull(profile.getBio());
        assertNull(profile.getAchievementsVisibility());
        assertNull(profile.getFavouritesVisibility());
    }
}