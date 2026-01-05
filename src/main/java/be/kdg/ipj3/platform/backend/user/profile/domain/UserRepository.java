package be.kdg.ipj3.platform.backend.user.profile.domain;

import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(UserId userId);
    List<User> findAllByIdIn(List<UserId> userIds);
    void save(User user);
    List<User> findAllById(List<UserId> userIds);
    void deleteAll();
    List<UserSearchResult> searchUsersWithRelationship(String query, UserId currentUserId);
}