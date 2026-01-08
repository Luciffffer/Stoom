package be.kdg.ipj3.platform.backend.user.api.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.ProfileDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        String username,
        String firstName,
        String lastName,
        ProfileDto profile,
        int tokenBalance,
        String avatarFrameUrl,
        boolean inAppNotificationsEnabled,
        boolean emailNotificationsEnabled
) {


    public static UserDto from(User user, String avatarFrameUrl, PublicFileManager publicFileManager) {
        Profile profile = user.getProfile();

        return new UserDto(
                user.getUserId().id(),
                user.getEmail().email(),
                user.getUsername().username(),
                user.getName().firstName(),
                user.getName().lastName(),
                ProfileDto.from(profile, publicFileManager),
                user.getTokenBalance(),
                avatarFrameUrl,
                profile.getNotificationPreferences().inApp(),
                profile.getNotificationPreferences().email()
        );
    }
}