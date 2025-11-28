package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaFriendRequestRepository extends JpaRepository<JpaFriendRequestEntity, UUID> {
    List<JpaFriendRequestEntity> findByReceiverUserIdAndStatus(UUID receiverUserId, FriendRequestStatus status);
    List<JpaFriendRequestEntity> findBySenderUserIdAndStatus(UUID senderId, FriendRequestStatus status);
}
