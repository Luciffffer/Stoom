package be.kdg.ipj3.platform.backend.user.profile.api.dtos;

import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;

import java.util.UUID;

public record ProfileDto(
        String avatarUrl,
        String bio,
        String bannerUrl,
        Visibility achievementsVisibility,
        Visibility favouritesVisibility
) {


    public static ProfileDto from(Profile profile) {
        return new ProfileDto(
                profile.getAvatarUrl(),
                profile.getBio(),
                profile.getBannerUrl(),
                profile.getAchievementsVisibility(),
                profile.getFavouritesVisibility()
        );
    }
}