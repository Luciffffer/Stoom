package be.kdg.ipj3.platform.backend.user;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;

import java.util.UUID;

public interface UserApi {
    User getUserById(UUID userId);
}
