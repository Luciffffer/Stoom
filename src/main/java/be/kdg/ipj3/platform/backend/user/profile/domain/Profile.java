package be.kdg.ipj3.platform.backend.user.profile.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public class Profile {
    private String AvatarUrl;
    private String bio;

    private Visibility achievementsVisibility;
    private Visibility favouritesVisibility;

    public Profile(String avatarUrl, String bio, Visibility achievementsVisibility, Visibility favouritesVisibility) {
        AvatarUrl = avatarUrl;
        this.bio = bio;
        this.achievementsVisibility = achievementsVisibility;
        this.favouritesVisibility = favouritesVisibility;
    }


    public static Profile create() {
        return new Profile("", "", Visibility.PUBLIC, Visibility.PUBLIC);
    }
    public static Profile create(String avatarUrl, String bio) {
        return new Profile(avatarUrl, bio, Visibility.PUBLIC, Visibility.PUBLIC);
    }


    public String getAvatarUrl() { return AvatarUrl; }
    public String getBio() { return bio; }
    public Visibility getAchievementsVisibility() { return achievementsVisibility; }
    public Visibility getFavouritesVisibility() { return favouritesVisibility; }
}
