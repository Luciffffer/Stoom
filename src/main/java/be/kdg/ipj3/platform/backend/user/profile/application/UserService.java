package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.user.profile.domain.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Collection;
import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    public UserService(final UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User update(final UserId userId, final String email, final String username) {
        log.debug("Syncing user {} with email {} and username {}", userId, email, username);
        return userRepository.findById(userId)
                .map(user -> updateExistingUser(user, email, username))
                .orElseGet(() -> create(userId, email, username));
    }

    private User updateExistingUser(final User user, final String email, final String username) {
        boolean changed = user.update(email, username);
        if (changed) {
            save(user);
            log.info("Updated user with id {} and email {}, username {}", user.getUserId().id(), email, username);
        }
        return user;
    }

    private User create(final UserId userId, final String email, final String username) {
        log.debug("Creating user with id {} and email {}, username {}", userId.id(), email, username);
        Assert.hasText(username, "Username must not be empty");
        var newUser = User.create(userId, new Email(email), username);
        save(newUser);

        log.info("Created new user with id {} and email {}, username {}", userId.id(), email, username);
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

    public List<User> getUsersByIds(List<UserId> userIds) {
        return userRepository.findAllById(userIds);
    }
}