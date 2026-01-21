package be.kdg.ipj3.chess.backend.infrastructure.persistence.user;

import be.kdg.ipj3.chess.backend.domain.user.User;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.domain.user.UserRepository;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.user.jpa.JpaUserEntity;
import be.kdg.ipj3.chess.backend.infrastructure.persistence.user.jpa.JpaUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbUserRepository implements UserRepository {

    private static final Logger log = LoggerFactory.getLogger(DbUserRepository.class);
    private final JpaUserRepository users;

    public DbUserRepository(JpaUserRepository users) {
        this.users = users;
    }

    // SELECT

    @Override
    public Optional<User> findById(UserId userId) {
        log.debug("Finding user by id {}", userId.value());
        return users.findById(userId.value())
                .map(JpaUserEntity::toDomain);
    }

    @Override
    public List<User> findAll() {
        log.debug("Finding all users");
        return users.findAll().stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }

    @Override
    public long count() {
        return users.count();
    }

    @Override
    public List<User> findTopByEloDesc(long limit, long offset) {
        return users.findTopByEloDesc(limit, offset).stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }

    @Override
    public long findRank(UserId userId) {
        return users.findRank(userId.value());
    }

    // INSERT & UPDATE

    @Override
    public void save(User user) {
        log.debug("Saving user with id {}", user.getId().value());
        users.save(JpaUserEntity.fromDomain(user));
    }

    // DELETE

    @Override
    public void delete(User entity) {
        log.debug("Deleting user with id {}", entity.getId().value());
        users.delete(JpaUserEntity.fromDomain(entity));
    }
}
