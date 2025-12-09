package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;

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