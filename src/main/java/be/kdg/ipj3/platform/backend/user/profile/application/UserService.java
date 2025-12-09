package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.application.exception.ImageUploadException;
import be.kdg.ipj3.platform.backend.common.application.exception.InvalidFileTypeException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

import static be.kdg.ipj3.platform.backend.common.util.file.FileUtils.extensionFromMimeType;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PublicFileManager publicFileManager;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(final UserRepository userRepository, PublicFileManager publicFileManager) {
        this.userRepository = userRepository;
        this.publicFileManager = publicFileManager;
    }

    @Transactional
    public User update(final UserId userId, final String email, final String username, final String firstName, final String lastName) {
        log.debug("Syncing user with id {} and email {}, username {}", userId.id(), email, username);

        return userRepository.findById(userId)
                .map(user -> updateExistingUser(user, email, username, firstName, lastName))
                .orElseGet(() -> create(userId, email, username, firstName, lastName));
    }

    private User updateExistingUser(
            final User user,
            final String email,
            final String username,
            final String firstName,
            final String lastName
    ) {
        log.debug("Updating existing user with id {} to email {}, username {} firstName {}, lastName {}", user.getUserId().id(), email, username, firstName, lastName);
        boolean changed = user.update(email, username, firstName, lastName);

        if (changed) {
            save(user);
            log.info("Updated user with id {} to email {}, username {} firstName {}, lastName {}", user.getUserId().id(), email, username, firstName, lastName);
        }
        return user;
    }

    private User create(final UserId userId, final String email, final String username, final String firstName, final String lastName) {
        log.debug("Creating user with id {} and email {}, username {}", userId.id(), email, username);
        Assert.hasText(username, "Username must not be empty");
        Assert.hasText(firstName, "First name must not be empty");
        Assert.hasText(lastName, "Last name must not be empty");
        var newUser = User.create(userId, new Email(email), username, firstName, lastName);
        save(newUser);

        log.info("Created new user with id {} and email {}, username {}", userId.id(), email, username);
        return newUser;

    }

    @Transactional(readOnly = true)
    public User getById(final UserId userId) {
        // Implementation to retrieve user by ID
        return userRepository.findById(userId)
                .orElseThrow(userId::notFound);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByIds(List<UserId> userIds) {
        return userRepository.findAllById(userIds);
    }

    private void save(final User user) {
        userRepository.save(user);
    }

    public User updateAvatar(UserId userId, MultipartFile file) {

        String filePath = saveFile(userId, file);

        User user = userRepository.findById(userId)
                .orElseThrow(userId::notFound);

        if (user.getProfile().getAvatarPath() != null && !user.getProfile().getAvatarPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getAvatarPath());
        }

        user.addProfilePicturePath(filePath);

        userRepository.save(user);

        return user;
    }

    public User removeAvatar(UserId userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(userId::notFound);

        if (user.getProfile().getAvatarPath() != null && !user.getProfile().getAvatarPath().isBlank()) {
            publicFileManager.deleteFile(user.getProfile().getAvatarPath());
        }

        user.removeProfilePicturePath();

        userRepository.save(user);

        return user;
    }

    private String saveFile(UserId userId, MultipartFile file) {
        try {
            String contentType = file.getContentType();
            if (contentType == null) {
                throw new IllegalArgumentException("Could not determine file type");
            }

            String extension = extensionFromMimeType(contentType);
            String filePath = "avatars/" + userId.id() + extension;

            publicFileManager.uploadFile(file.getBytes(), filePath, contentType);

            return filePath;
        } catch (IOException e) {
            throw new ImageUploadException("Failed to upload avatar");
        } catch (IllegalArgumentException e) {
            throw new InvalidFileTypeException("Invalid file type");
        }
    }
}