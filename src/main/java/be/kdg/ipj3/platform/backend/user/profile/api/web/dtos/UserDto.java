package be.kdg.ipj3.platform.backend.user.profile.api.web.dtos;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        String username,
        String firstName,
        String lastName,
        ProfileDto profile
) {


    public static UserDto from(User user, PublicFileManager publicFileManager) {
        Profile profile = user.getProfile();

        return new UserDto(
                user.getUserId().id(),
                user.getEmail().email(),
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                ProfileDto.from(profile, publicFileManager)
        );
    }
}