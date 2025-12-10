package be.kdg.ipj3.platform.backend.user.profile.api.internal;

import be.kdg.ipj3.platform.backend.user.internalapi.UserApi;
import be.kdg.ipj3.platform.backend.user.internalapi.UserView;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserApiImpl implements UserApi {

    private final UserService userService;

    public UserApiImpl(UserService userService) {
        this.userService = userService;
    }

    @Override
    public UserView getUserById(UUID userId) {
        User user = userService.getById(new UserId(userId));
        return mapToView(user);
    }

    private UserView mapToView(User user) {
        return new UserView(
                user.getUserId().id(),
                user.getEmail().email(),
                user.getUsername().username(),
                user.getName().firstName(),
                user.getName().lastName(),
                user.getProfile().getAvatarPath()
        );
    }
}
