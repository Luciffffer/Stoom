package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaFriendRequestRepository extends JpaRepository<JpaFriendRequestEntity, UUID> {
    List<JpaFriendRequestEntity> findByReceiverUserIdAndStatus(UUID receiverUserId, FriendRequestStatus status);
    List<JpaFriendRequestEntity> findBySenderUserIdAndStatus(UUID senderId, FriendRequestStatus status);

    @Query("SELECT fr FROM JpaFriendRequestEntity fr " +
            "WHERE ((fr.senderUserId = :senderId AND fr.receiverUserId = :receiverId) " +
            "OR (fr.senderUserId = :receiverId AND fr.receiverUserId = :senderId)) " +
            "AND fr.status = :status")
    Optional<JpaFriendRequestEntity> findByReceiverUserIdAndSenderUserIdAndStatus(
            @Param("receiverId") UUID receiverId,
            @Param("senderId") UUID senderId,
            @Param("status") FriendRequestStatus status);
}
