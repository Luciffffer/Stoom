package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

@AggregateRoot
public class FriendRequest {

    private final FriendRequestId id;
    private final UserId senderPlayerId;
    private final UserId receiverPlayerId;
    private final FriendRequestStatus status;
    private final LocalDateTime sentAt;
    private final LocalDateTime respondedAt;

    public FriendRequest(FriendRequestId id, UserId senderPlayerId, UserId receiverPlayerId, FriendRequestStatus status, LocalDateTime sentAt, LocalDateTime respondedAt) {
        this.id = id;
        this.senderPlayerId = senderPlayerId;
        this.receiverPlayerId = receiverPlayerId;
        this.status = status;
        this.sentAt = sentAt;
        this.respondedAt = respondedAt;
    }

    /**
     * Sends a new friend request from sender to receiver.
     * @throws IllegalArgumentException if sender or receiver is null, or if sender and receiver are the same
     */
    public static FriendRequest send(UserId sender, UserId receiver) {
        if (sender == null) {
            throw new IllegalArgumentException("Sender cannot be null");
        }
        if (receiver == null) {
            throw new IllegalArgumentException("Receiver cannot be null");
        }
        if (sender.equals(receiver)) {
            throw new IllegalArgumentException("Sender cannot send a friend request to themselves");
        }

        return new FriendRequest(
                FriendRequestId.create(),
                sender,
                receiver,
                FriendRequestStatus.PENDING,
                LocalDateTime.now(),
                null
        );
    }

    public FriendRequest accept(UserId actingUser) {
        if (!receiverPlayerId.equals(actingUser)) {
            throw new IllegalArgumentException("Only the receiver can accept a request");
        }
        if (status != FriendRequestStatus.PENDING) {
            throw new IllegalStateException("Friend request is not pending");
        }

        return new FriendRequest(
                id,
                senderPlayerId,
                receiverPlayerId,
                FriendRequestStatus.ACCEPTED,
                sentAt,
                LocalDateTime.now()
        );
    }

    public FriendRequest reject(UserId actingUser) {
        if (!receiverPlayerId.equals(actingUser)) {
            throw new IllegalArgumentException("Only the receiver can reject a request");
        }
        if (status != FriendRequestStatus.PENDING) {
            throw new IllegalStateException("Friend request is not pending");
        }

        return new FriendRequest(
                id,
                senderPlayerId,
                receiverPlayerId,
                FriendRequestStatus.REJECTED,
                sentAt,
                LocalDateTime.now()
        );
    }

    public FriendRequest cancel() {
        if (this.status != FriendRequestStatus.PENDING) {
            throw new IllegalStateException("Only pending friend requests can be cancelled");
        }

        return new FriendRequest(
                this.id,
                this.senderPlayerId,
                this.receiverPlayerId,
                FriendRequestStatus.REVOKED,
                this.sentAt,
                LocalDateTime.now()
        );
    }

    public FriendRequestId getId() { return id; }

    public UserId getReceiverPlayerId() { return receiverPlayerId; }

    public LocalDateTime getRespondedAt() { return respondedAt; }

    public UserId getSenderPlayerId() { return senderPlayerId; }

    public LocalDateTime getSentAt() { return sentAt; }

    public FriendRequestStatus getStatus() { return status; }
}
