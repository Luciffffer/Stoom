package be.kdg.ipj3.platform.backend.user.profile.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.user.profile.application.dtos.UserSearchResultDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.*;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Email;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Name;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.user.Username;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.List;
import java.util.function.Function;

@Service
public class UserService {
    private final UserRepository userRepository;
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final DomainEventPublisher domainEventPublisher;

    @Value("${tokens.starting-balance:500}")
    private int startingTokenBalance;

    public UserService(final UserRepository userRepository, DomainEventPublisher domainEventPublisher) {
        this.userRepository = userRepository;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Transactional
    public User update(final UserId userId, final String email, final String username, final String firstName,
                       final String lastName) {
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
            final String lastName) {
        log.debug("Updating existing user with id {} to email {}, username {} firstName {}, lastName {}",
                user.getUserId().id(), email, username, firstName, lastName);
        boolean changed = user.update(email, username, firstName, lastName);

        if (changed) {
            save(user);
            log.info("Updated user with id {} to email {}, username {} firstName {}, lastName {}",
                    user.getUserId().id(), email, username, firstName, lastName);
        }
        return user;
    }

    private User create(final UserId userId, final String email, final String username, final String firstName,
                        final String lastName) {
        log.debug("Creating user with id {} and email {}, username {}", userId.id(), email, username);
        Assert.hasText(username, "Username must not be empty");
        var newUser = User.create(userId, new Email(email), new Username(username), new Name(firstName, lastName),
                startingTokenBalance);
        save(newUser);

        log.info("Created new user with id {} and email {}, username {}", userId.id(), email, username);
        return newUser;
    }

    @Transactional(readOnly = true)
    public User getById(final UserId userId) {
        return userRepository.findById(userId)
                .orElseThrow(userId::notFound);
    }

    @Transactional(readOnly = true)
    public List<User> getUsersByIds(List<UserId> userIds) {
        return userRepository.findAllById(userIds);
    }

    @Transactional(readOnly = true)
    public List<UserSearchResultDto> searchUsersWithRelationship(
            String query,
            UserId currentUserId,
            PublicFileManager publicFileManager,
            Function<UserId, String> avatarFrameResolver
    ) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        return userRepository.searchUsersWithRelationship(query, currentUserId).stream()
                .map(result -> UserSearchResultDto.from(result, publicFileManager,
                        avatarFrameResolver.apply(result.userId())))
                .toList();
    }

    private void save(final User user) {
        domainEventPublisher.publishEvents(user);
        userRepository.save(user);
    }
}