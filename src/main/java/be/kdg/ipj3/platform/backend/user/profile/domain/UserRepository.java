package be.kdg.ipj3.platform.backend.user.profile.domain;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(UserId userId);

    void save(User user);
}