package be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendrequest.jpa;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipId;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "friend_requests")
public class JpaFriendRequestEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID senderUserId;

    @Column(nullable = false)
    private UUID receiverUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FriendRequestStatus status;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    @Column
    private LocalDateTime respondedAt;

    protected JpaFriendRequestEntity() {} // Required by JPA

    public JpaFriendRequestEntity(
            UUID id,
            UUID senderUserId,
            UUID receiverUserId,
            FriendRequestStatus status,
            LocalDateTime sentAt,
            LocalDateTime respondedAt
    ) {
        this.id = id;
        this.senderUserId = senderUserId;
        this.receiverUserId = receiverUserId;
        this.status = status;
        this.sentAt = sentAt;
        this.respondedAt = respondedAt;
    }

    public static JpaFriendRequestEntity fromDomain(FriendRequest request) {
        return new JpaFriendRequestEntity(
                request.getId().id(),
                request.getSenderPlayerId().id(),
                request.getReceiverPlayerId().id(),
                request.getStatus(),
                request.getSentAt(),
                request.getRespondedAt()
        );
    }

    public FriendRequest toDomain() {
        return new FriendRequest(
                new FriendRequestId(id),
                new UserId(senderUserId),
                new UserId(receiverUserId),
                status,
                sentAt,
                respondedAt
        );
    }
}