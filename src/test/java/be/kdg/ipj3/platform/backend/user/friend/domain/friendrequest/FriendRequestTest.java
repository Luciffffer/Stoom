package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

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
        assertNotNull(request.getId());
        assertEquals(sender, request.getSenderPlayerId());
        assertEquals(receiver, request.getReceiverPlayerId());
        assertEquals(FriendRequestStatus.PENDING, request.getStatus());
        assertNotNull(request.getSentAt());
        assertNull(request.getRespondedAt());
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