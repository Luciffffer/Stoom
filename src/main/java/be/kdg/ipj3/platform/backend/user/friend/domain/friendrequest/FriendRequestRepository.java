package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FriendRequestRepository {
    void save(FriendRequest request);
    List<FriendRequest> findAllByReceiverIdAndStatus(UserId receiverId, FriendRequestStatus status);
    List<FriendRequest> findAllBySenderIdAndStatus(UserId senderId, FriendRequestStatus status);
    Optional<FriendRequest> findByReceiverIdAndSenderId(UserId receiverId, UserId senderId);
}
