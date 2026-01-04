package be.kdg.ipj3.platform.backend.user.api;

import java.util.UUID;

public interface UserApi {
    UserView getUserById(UUID userId);

    boolean allowsInAppNotifications(UserId userId);

    boolean allowsEmailNotifications(UserId userId);

    String getEmailForUser(UserId userId);
}
