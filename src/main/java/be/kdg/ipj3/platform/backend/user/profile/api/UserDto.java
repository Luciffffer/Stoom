package be.kdg.ipj3.platform.backend.user.profile.api;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.util.UUID;

public record UserDto(UUID id, String email, String username) {

    public static UserDto from(final User user) {
        return new UserDto(
                user.getUserId().id(), // assuming UserId has an `id()` method returning a String or UUID
                user.getEmail().email(), // assuming Email has a `value()` method returning String
                user.getUsername()
        );
    }
}
