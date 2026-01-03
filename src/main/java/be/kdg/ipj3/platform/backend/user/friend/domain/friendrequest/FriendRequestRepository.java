package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.api.UserId;

import java.util.List;
import java.util.Optional;

public interface FriendRequestRepository {
    void save(FriendRequest request);
    Optional<FriendRequest> findById(FriendRequestId id);
    List<FriendRequest> findAllByReceiverIdAndStatus(UserId receiverId, FriendRequestStatus status);
    List<FriendRequest> findAllBySenderIdAndStatus(UserId senderId, FriendRequestStatus status);
    Optional<FriendRequest> findByReceiverIdAndSenderIdAndStatus(UserId receiverId, UserId senderId, FriendRequestStatus status);
}
