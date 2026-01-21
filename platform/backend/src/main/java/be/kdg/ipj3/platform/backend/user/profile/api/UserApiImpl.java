package be.kdg.ipj3.platform.backend.user.profile.api;

import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.cosmetic.application.UserCosmeticService;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.Cosmetic;
import be.kdg.ipj3.platform.backend.user.cosmetic.domain.cosmetic.CosmeticType;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.ProfileDto;
import be.kdg.ipj3.platform.backend.user.profile.application.UserService;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserApiImpl implements UserApi {

    private final UserService userService;
    private final PublicFileManager publicFileManager;
    private final UserCosmeticService userCosmeticService;

    public UserApiImpl(UserService userService, PublicFileManager publicFileManager, UserCosmeticService userCosmeticService) {
        this.userService = userService;
        this.publicFileManager = publicFileManager;
        this.userCosmeticService = userCosmeticService;
    }

    @Override
    public UserDto getUserById(UUID userId) {
        User user = userService.getById(new UserId(userId));
        return mapToView(user);
    }

    @Override
    public boolean allowsInAppNotifications(UserId userId) {
        User user = userService.getById(userId);
        return user.getProfile().getNotificationPreferences().inApp();
    }

    @Override
    public boolean allowsEmailNotifications(UserId userId) {
        User user = userService.getById(userId);
        return user.getProfile().getNotificationPreferences().email();
    }

    @Override
    public String getEmailForUser(UserId userId) {
        User user = userService.getById(userId);
        return user.getEmail().email();
    }

    private UserDto mapToView(User user) {
        var cosmetic = userCosmeticService.getActiveUserCosmeticOfType(user.getUserId(), CosmeticType.AVATAR_FRAME);
        return UserDto.from(user, cosmetic.map(Cosmetic::getImageUrl).orElse(null), publicFileManager);
    }
}
