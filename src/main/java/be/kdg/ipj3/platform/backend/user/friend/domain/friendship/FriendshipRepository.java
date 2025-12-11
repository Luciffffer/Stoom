package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import java.util.List;
import java.util.Optional;

public interface FriendshipRepository {
    void save(Friendship friendship);
    List<Friendship> findAllByUserId(UserId userId);
    Optional<Friendship> findByUserIds(UserId userId1, UserId userId2);
    Optional<Friendship> findById(FriendshipId id);
    void delete(Friendship friendship);
    Optional<Friendship> findFriendshipBetweenUsers(UserId userA, UserId userB);
}
