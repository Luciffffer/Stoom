package be.kdg.ipj3.platform.backend.user.api;

import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;

import java.util.UUID;

public interface UserApi {
    UserDto getUserById(UUID userId);

    boolean allowsInAppNotifications(UserId userId);

    boolean allowsEmailNotifications(UserId userId);

    String getEmailForUser(UserId userId);
}
