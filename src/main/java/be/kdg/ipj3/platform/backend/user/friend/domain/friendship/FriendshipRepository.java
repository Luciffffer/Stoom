package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;


import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.bouncycastle.math.ec.rfc7748.X448;

import java.util.Collection;
import java.util.List;

public interface FriendshipRepository {
    void save(Friendship friendship);
    List<Friendship> findAllByUserId(UserId userId);
}
