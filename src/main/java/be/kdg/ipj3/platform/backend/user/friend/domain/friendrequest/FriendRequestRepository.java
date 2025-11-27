package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;

import java.util.List;

public interface FriendRequestRepository {
    void save(FriendRequest request);
    List<FriendRequest> findAllByReceiverIdAndStatus(UserId receiverId, FriendRequestStatus status);
    List<FriendRequest> findAllBySenderIdAndStatus(UserId senderId, FriendRequestStatus status);

}
