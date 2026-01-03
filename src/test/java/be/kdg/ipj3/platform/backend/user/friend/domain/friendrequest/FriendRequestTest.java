package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FriendRequestTest {

    // region Send
    @Test
    void sendShouldCreatePendingFriendRequestWithTimestamps() {
        // Arrange
        UserId sender = UserId.create();
        UserId receiver = UserId.create();

        // Act
        FriendRequest request = FriendRequest.send(sender, receiver);

        // Assert
        assertNotNull(request.id());
        assertEquals(sender, request.senderPlayerId());
        assertEquals(receiver, request.receiverPlayerId());
        assertEquals(FriendRequestStatus.PENDING, request.status());
        assertNotNull(request.sentAt());
        assertNull(request.respondedAt());
    }

    @Test
    void sendShouldThrowWhenSenderIsNull() {
        // Arrange
        UserId receiver = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> FriendRequest.send(null, receiver));
    }

    @Test
    void sendShouldThrowWhenReceiverIsNull() {
        // Arrange
        UserId sender = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> FriendRequest.send(sender, null));
    }

    @Test
    void sendShouldThrowWhenSenderEqualsReceiver() {
        // Arrange
        UserId id = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> FriendRequest.send(id, id));
    }

    // endregion
}