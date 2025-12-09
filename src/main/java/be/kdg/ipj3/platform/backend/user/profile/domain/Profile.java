package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.Entity;

@Entity
public class Profile {
    private String avatarPath;
    private String bio;
    private String bannerUrl;

    private Visibility achievementsVisibility;
    private Visibility favouritesVisibility;

    public Profile(String avatarPath, String bio, String bannerUrl, Visibility achievementsVisibility, Visibility favouritesVisibility) {
        this.avatarPath = avatarPath;
        this.bannerUrl = bannerUrl;
        this.bio = bio;
        this.achievementsVisibility = achievementsVisibility;
        this.favouritesVisibility = favouritesVisibility;
    }


    public static Profile create() {
        return new Profile("", "", "https://i.redd.it/ey228g4k21t51.png", Visibility.PUBLIC, Visibility.PUBLIC);
    }
    public static Profile create(String avatarUrl, String bio, String bannerUrl) {
        return new Profile(avatarUrl, bio, bannerUrl, Visibility.PUBLIC, Visibility.PUBLIC);
    }


    public String getAvatarPath() { return avatarPath; }
    public String getBio() { return bio; }
    public Visibility getAchievementsVisibility() { return achievementsVisibility; }
    public Visibility getFavouritesVisibility() { return favouritesVisibility; }
    public String getBannerUrl() {return bannerUrl; }

    public void addProfilePicturePath(String filePath) {
        this.avatarPath = filePath;
    }
}
