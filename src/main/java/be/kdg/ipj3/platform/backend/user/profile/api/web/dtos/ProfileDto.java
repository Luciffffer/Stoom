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


        String avatar;
        if (profile.getAvatarPath() == null || profile.getAvatarPath().isEmpty()) {
            avatar = "https://img.icons8.com/nolan/1200/user-default.jpg";
        } else {
            avatar = publicFileManager.getPublicUrl(profile.getAvatarPath());
        }

        String banner;
        if (profile.getBannerPath() == null || profile.getBannerPath().isEmpty()) {
            banner = "https://i.redd.it/ey228g4k21t51.png";
        } else {
            banner = publicFileManager.getPublicUrl(profile.getBannerPath());
        }

        return new ProfileDto(
                avatar,
                profile.getBio(),
                banner,
                profile.getAchievementsVisibility(),
                profile.getFavouritesVisibility()
        );
    }
}