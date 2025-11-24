package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.api.UserController;
import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(UserController.class);

    public UserService(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User update(final UserId userId, final String email) {
        log.debug("Syncing user {} with email {}", userId, email);
        return userRepository.findById(userId)
                .map(user -> updateExistingUser(user, email))
                .orElseGet(() -> create(userId, email));
    }

    private User updateExistingUser(final User user, final String email) {
        boolean changed = user.update(email);
        if (changed) {
            save(user);
            log.info("Updated user with id {} and email {}", user.getUserId().id(), email);
        }
        return user;
    }

    private User create(final UserId userId, final String email) {
        log.debug("Creating user with id {} and email {}", userId.id(), email);

        var newUser = User.create(userId, new Email(email));
        save(newUser);

        log.info("Created new user with id {} and email {}", userId.id(), email);
        return newUser;

    }

    public User getById(final UserId userId) {
        // Implementation to retrieve user by ID
        return userRepository.findById(userId)
                .orElseThrow(userId::notFound);
    }

    public void save(final User user) {
        userRepository.save(user);
    }
}