package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;

public record ProfileDto(
        String avatarUrl,
        String bio,
        String bannerUrl,
        Visibility achievementsVisibility,
        Visibility favouritesVisibility
) {

    public static ProfileDto from(Profile profile, PublicFileManager publicFileManager) {
        return new ProfileDto(
                publicFileManager.getPublicUrl(profile.getAvatarPath()),
                profile.getBio(),
                publicFileManager.getPublicUrl(profile.getBannerPath()),
                profile.getAchievementsVisibility(),
                profile.getFavouritesVisibility()
        );
    }
}