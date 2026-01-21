package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.Entity;

@Entity
public class Profile {
    private String avatarPath;
    private String bannerPath;
    private final String bio;

    private Visibility achievementsVisibility;
    private Visibility favouritesVisibility;

    private NotificationPreferences notificationPreferences;

    public Profile(String avatarPath, String bio, String bannerPath, Visibility achievementsVisibility, Visibility favouritesVisibility, NotificationPreferences notificationPreferences) {
        this.avatarPath = avatarPath;
        this.bannerPath = bannerPath;
        this.bio = bio;
        this.achievementsVisibility = achievementsVisibility;
        this.favouritesVisibility = favouritesVisibility;
        this.notificationPreferences = notificationPreferences;
    }


    public static Profile create() {
        return new Profile("", "", "", Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());
    }

    public static Profile create(final String avatarUrl, final String bio, final String bannerUrl) {
        return new Profile(avatarUrl, bio, bannerUrl, Visibility.PUBLIC, Visibility.PUBLIC, NotificationPreferences.defaultSettings());
    }


    public String getAvatarPath() {
        return avatarPath;
    }

    public String getBio() {
        return bio;
    }

    public Visibility getAchievementsVisibility() {
        return achievementsVisibility;
    }

    public Visibility getFavouritesVisibility() {
        return favouritesVisibility;
    }

    public String getBannerPath() {
        return bannerPath;
    }

    public void addProfilePicturePath(String filePath) {
        this.avatarPath = filePath;
    }

    public void addBannerPicturePath(String filePath) {
        this.bannerPath = filePath;
    }

    public void setFavouritesVisibility(final Visibility profileVisibility) {
        this.favouritesVisibility = profileVisibility;
    }

    public void setAchievementsVisibility(final Visibility achievementsVisibility) {
        this.achievementsVisibility = achievementsVisibility;
    }

    public NotificationPreferences getNotificationPreferences() {
        return notificationPreferences;
    }

    public void setNotificationPreferences(NotificationPreferences notificationPreferences) {
        this.notificationPreferences = notificationPreferences;
    }
}