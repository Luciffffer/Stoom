package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserSearchResult;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa.JpaUserEntity;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa.JpaUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbUserRepository implements UserRepository {

    private final JpaUserRepository jpaUserRepository;
    private final static Logger log = LoggerFactory.getLogger(DbUserRepository.class);

    public DbUserRepository(JpaUserRepository jpaUserRepository) {
        this.jpaUserRepository = jpaUserRepository;
    }

    @Override
    public Optional<User> findById(UserId userId) {
        log.debug("Finding user with id {}", userId.id());
        try {
            return jpaUserRepository.findById(userId.id())
                    .map(JpaUserEntity::toDomain);
        } catch (Exception e) {
            log.error("Exception occurred while finding user by ID {}: {}", userId.id(), e.getMessage());
            throw e;
        }
    }

    @Override
    public List<User> findAllByIdIn(List<UserId> userIds) {
        List<JpaUserEntity> entities = jpaUserRepository.findAllById(
                userIds.stream().map(UserId::id).toList());

        return entities.stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }

    @Override
    public void save(User user) {
        log.debug("Saving user with id {}", user.getUserId().id());
        var entity = JpaUserEntity.fromDomain(user);
        log.debug("Converted user to JPA entity: {}", entity);
        jpaUserRepository.save(entity);
        log.debug("User with id {} saved successfully", user.getUserId().id());
    }

    @Override
    public List<User> findAllById(List<UserId> userIds) {
        return jpaUserRepository.findAllById(
                        userIds.stream().map(UserId::id).toList()).stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteAll() {
        log.debug("Deleting all users from the repository");
        jpaUserRepository.deleteAll();
        log.debug("All users deleted successfully");
    }

    @Override
    public List<UserSearchResult> searchUsersWithRelationship(String query, UserId currentUserId) {
        log.debug("Searching users with relationship status for query '{}', current user {}", query, currentUserId.id());
        return jpaUserRepository.searchUsersWithRelationship(query, currentUserId.id())
                .stream()
                .map(p -> new UserSearchResult(
                        new UserId(p.getId()),
                        p.getUsername(),
                        p.getAvatarPath(),
                        p.getRelationshipStatus(),
                        p.getFriendRequestId()))
                .toList();
    }
}
