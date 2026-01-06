package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.application.exception.ImageUploadException;
import be.kdg.ipj3.platform.backend.common.application.exception.InvalidFileTypeException;
import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.application.identity.IdentityProviderSyncService;
import be.kdg.ipj3.platform.backend.user.profile.domain.NotificationPreferences;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Service
@Transactional
public class ProfileService {

    private final UserRepository userRepository;
    private final PublicFileManager publicFileManager;
    private static final Logger log = LoggerFactory.getLogger(ProfileService.class);
    private final IdentityProviderSyncService identityProviderSyncService;
    private final DomainEventPublisher domainEventPublisher;


    public ProfileService(UserRepository userRepository, PublicFileManager publicFileManager, IdentityProviderSyncService identityProviderSyncService, DomainEventPublisher domainEventPublisher) {
        this.userRepository = userRepository;
        this.publicFileManager = publicFileManager;
        this.identityProviderSyncService = identityProviderSyncService;
        this.domainEventPublisher = domainEventPublisher;
    }

    public User updateAvatar(UserId userId, MultipartFile file) {
        log.debug("Updating avatar for user with id {}", userId.id());
        User user = findUserOrThrow(userId);
        String oldPath = user.getProfile().getAvatarPath();

        String filePath = saveFile(userId, file, "avatars/");

        if (oldPath != null && !oldPath.isBlank() && !oldPath.equals(filePath)) {
            publicFileManager.deleteFile(oldPath);
        }

        user.addProfilePicturePath(filePath);

        save(user);
        log.info("Updated avatar for user with id {}", userId.id());
        return user;
    }


    public User updateBanner(UserId userId, MultipartFile file) {
        log.debug("Updating banner for user with id {}", userId.id());
        User user = findUserOrThrow(userId);
        String oldPath = user.getProfile().getBannerPath();

        String filePath = saveFile(userId, file, "banners/");

        if (oldPath != null && !oldPath.isBlank() && !oldPath.equals(filePath)) {
            publicFileManager.deleteFile(oldPath);
        }

        user.addBannerPicturePath(filePath);

        save(user);
        log.info("Updated banner for user with id {}", userId.id());
        return user;
    }

    public User updateUser(UserId userId, String email, String username, String firstName, String lastName, Visibility profileVisibility, Visibility achievementsVisibility, NotificationPreferences notificationPreferences) {
        User user = findUserOrThrow(userId);
        boolean changedUser = user.update(email, username, firstName, lastName);
        boolean changedProfile = user.updateProfile(profileVisibility, achievementsVisibility, notificationPreferences);


        if (changedUser || changedProfile) {
            save(user);
            log.info("Updated user with id {} to email {}, username {} firstName {}, lastName {}", user.getUserId().id(), email, username, firstName, lastName);
        }

        if (changedUser) {
            identityProviderSyncService.syncUserWithIdentityProvider(user);

        }
        return user;
    }

    private void save(User user) {
        userRepository.save(user);
        domainEventPublisher.publishEvents(user);
    }

    public User removeAvatar(UserId userId) {
        User user = findUserOrThrow(userId);

        if (user.getProfile().getAvatarPath() != null && !user.getProfile().getAvatarPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getAvatarPath());
        }

        user.removeProfilePicturePath();

        save(user);

        return user;
    }

    public User removeBanner(UserId userId) {
        User user = findUserOrThrow(userId);

        if (user.getProfile().getBannerPath() != null && !user.getProfile().getBannerPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getBannerPath());
        }

        user.removeBannerPicturePath();

        save(user);

        return user;

    }

    private String saveFile(final UserId userId, final MultipartFile file, final String path) {
        final String contentType = file.getContentType();
        final String filePath = buildImagePath(userId, contentType, path);
        try {
            publicFileManager.uploadFile(file.getBytes(), filePath, contentType);
            return filePath;
        } catch (IOException e) {
            throw new ImageUploadException("Failed to upload avatar");
        }
    }

    // Helper methods

    private User findUserOrThrow(UserId id) {
        return userRepository.findById(id).orElseThrow(id::notFound);
    }

    private static String buildImagePath(UserId userId, String contentType, String pathPrefix) {
        String extension = getImageFileExtension(contentType);
        return pathPrefix + userId.id() + "_" + System.currentTimeMillis() + extension;
    }

    private static String getImageFileExtension(String contentType) {
        if (contentType == null) {
            throw new InvalidFileTypeException("No content type provided");
        }
        return switch (contentType) {
            case "image/png" -> ".png";
            case "image/jpeg" -> ".jpg";
            case "image/webp" -> ".webp";
            default -> throw new InvalidFileTypeException("Unsupported file type: " + contentType);
        };
    }
}