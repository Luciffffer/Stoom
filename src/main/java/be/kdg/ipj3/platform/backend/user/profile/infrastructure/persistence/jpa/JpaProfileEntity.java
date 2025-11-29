package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.profile.domain.*;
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

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    private JpaUserEntity user;

    @Version
    private Long version;  // <-- add this



    protected JpaProfileEntity() {}

    public JpaProfileEntity(UUID userId, String avatarUrl, String bio, String bannerUrl, Visibility achievementsVisibility, Visibility favouritesVisibility) {
        this.userId = userId;
        this.avatarUrl = avatarUrl;
        this.bio = bio;
        this.bannerUrl = bannerUrl;
        this.achievementsVisibility = achievementsVisibility;
        this.favouritesVisibility = favouritesVisibility;
    }


    public static JpaProfileEntity fromDomain(UUID userId, Profile profile) {
        return new JpaProfileEntity(userId,
                profile.getAvatarUrl(),
                profile.getBio(),
                profile.getBannerUrl(),
                profile.getAchievementsVisibility(),
                profile.getFavouritesVisibility()
        );
    }

    public Profile toDomain() {
        return new Profile(
                this.avatarUrl,
                this.bio,
                this.bannerUrl,
                this.achievementsVisibility,
                this.favouritesVisibility
        );
    }
}
