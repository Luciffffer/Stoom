package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;

import java.util.UUID;

public class FriendRequestSentEvent extends DomainEvent {

    private final UUID friendRequestId;
    private final UUID senderId;
    private final String senderUsername;
    private final UUID receiverId;

    public FriendRequestSentEvent(
            final UUID friendRequestId,
            final UUID senderId,
            final String senderUsername,
            final UUID receiverId) {
        super();
        this.friendRequestId = friendRequestId;
        this.senderId = senderId;
        this.senderUsername = senderUsername;
        this.receiverId = receiverId;
    }

    public UUID getFriendRequestId() {
        return friendRequestId;
    }

    public UUID getSenderId() {
        return senderId;
    }

    public String getSenderUsername() {
        return senderUsername;
    }

    public UUID getReceiverId() {
        return receiverId;
    }
}
