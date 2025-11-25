package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;

import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import java.util.List;

public interface FriendshipRepository {
    void save(Friendship friendship);
    List<Friendship> findAllByUserId(UserId userId);
}
