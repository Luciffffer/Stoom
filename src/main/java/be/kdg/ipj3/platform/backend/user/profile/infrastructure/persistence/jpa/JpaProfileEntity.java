package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.profile.domain.NotificationPreferences;
import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "profiles")
public class JpaProfileEntity {
    @Id
    private UUID userId;

    private String avatarUrl;
    private String bio;
    private String bannerUrl;

    @Enumerated(EnumType.STRING)
    private Visibility achievementsVisibility;

    @Enumerated(EnumType.STRING)
    private Visibility favouritesVisibility;

    private boolean inAppNotifications;
    private boolean emailNotifications;

    protected JpaProfileEntity() {}

    public JpaProfileEntity(UUID userId, String avatarUrl, String bio, String bannerUrl, Visibility achievementsVisibility, Visibility favouritesVisibility, boolean inAppNotifications, boolean emailNotifications) {
        this.userId = userId;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.bannerUrl = bannerUrl;
        this.achievementsVisibility = achievementsVisibility;
        this.favouritesVisibility = favouritesVisibility;
        this.inAppNotifications = inAppNotifications;
        this.emailNotifications = emailNotifications;
    }

    // Setters

    public static JpaProfileEntity fromDomain(UUID userId, Profile profile) {
        return new JpaProfileEntity(userId,
                profile.getAvatarPath(),
                profile.getBio(),
                profile.getBannerPath(),
                profile.getAchievementsVisibility(),
                profile.getFavouritesVisibility(),
                profile.getNotificationPreferences().inApp(),
                profile.getNotificationPreferences().email()
        );
    }

    public Profile toDomain() {
        return new Profile(
                this.avatarUrl,
                this.bio,
                this.bannerUrl,
                this.achievementsVisibility,
                this.favouritesVisibility,
                new NotificationPreferences(this.inAppNotifications, this.emailNotifications)
        );
    }
}