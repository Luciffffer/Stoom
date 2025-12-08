package be.kdg.ipj3.platform.backend.user.internalapi;

import java.util.UUID;

public interface UserApi {
    UserView getUserById(UUID userId);
}
