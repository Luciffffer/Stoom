package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.application.exception.ImageUploadException;
import be.kdg.ipj3.platform.backend.common.application.exception.InvalidFileTypeException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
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


    public ProfileService(UserRepository userRepository, PublicFileManager publicFileManager) {
        this.userRepository = userRepository;
        this.publicFileManager = publicFileManager;
    }

    public User updateAvatar(UserId userId, MultipartFile file) {
        log.debug("Updating avatar for user with id {}", userId.id());
        String filePath = saveFile(userId, file);

        User user = findUserOrThrow(userId);

        if (user.getProfile().getAvatarPath() != null && !user.getProfile().getAvatarPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getAvatarPath());
        }

        user.addProfilePicturePath(filePath);

        userRepository.save(user);
        log.info("Updated avatar for user with id {}", userId.id());
        return user;
    }

    public User removeAvatar(UserId userId) {
        User user = findUserOrThrow(userId);

        if (user.getProfile().getAvatarPath() != null && !user.getProfile().getAvatarPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getAvatarPath());
        }

        user.removeProfilePicturePath();

        userRepository.save(user);

        return user;
    }

    private String saveFile(final UserId userId, final MultipartFile file) {
        final String contentType = file.getContentType();
        final String filePath = buildAvatarPath(userId, contentType);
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

    private static String buildAvatarPath(UserId userId, String contentType) {
        String extension = getImageFileExtension(contentType);
        return "avatars/" + userId.id() + extension;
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
