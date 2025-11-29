package be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence;

import be.kdg.ipj3.platform.backend.user.profile.domain.User;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserRepository;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa.JpaUserEntity;
import be.kdg.ipj3.platform.backend.user.profile.infrastructure.persistence.jpa.JpaUserRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbUserRepository implements UserRepository {

    private final JpaUserRepository jpaUserRepository;

    public DbUserRepository(JpaUserRepository jpaUserRepository) {
        this.jpaUserRepository = jpaUserRepository;
    }

    @Override
    public Optional<User> findById(UserId userId) {
        return jpaUserRepository.findById(userId.id())
                .map(JpaUserEntity::toDomain);
    }

    @Override
    public List<User> findAllByIdIn(List<UserId> userIds) {
        List<JpaUserEntity> entities = jpaUserRepository.findAllById(
                userIds.stream().map(UserId::id).toList()
        );

        return entities.stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }

    @Override
    public void save(User user) {
        jpaUserRepository.save(JpaUserEntity.fromDomain(user));
    }

    @Override
    public List<User> findAllById(List<UserId> userIds) {
        return jpaUserRepository.findAllById(
                        userIds.stream().map(UserId::id).toList()).stream()
                .map(JpaUserEntity::toDomain)
                .toList();
    }
}
