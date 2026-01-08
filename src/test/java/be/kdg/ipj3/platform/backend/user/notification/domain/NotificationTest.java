package be.kdg.ipj3.platform.backend.user.notification.domain;

import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NotificationTest {

    // region Create

    @Test
    void createShouldCreateUnreadNotificationWithTimestamp() {
        // Arrange
        UserId userId = UserId.create();
        NotificationType type = NotificationType.FRIEND_REQUEST;
        String title = "New Friend Request";
        String message = "Bob wants to add you as a friend";
        String relatedEntityId = "friend-request-123";

        // Act
        Notification notification = Notification.create(userId, null, type, title, message, relatedEntityId);

        // Assert
        assertNotNull(notification.getId());
        assertEquals(userId, notification.getUserId());
        assertEquals(type, notification.getType());
        assertEquals(title, notification.getTitle());
        assertEquals(message, notification.getMessage());
        assertEquals(relatedEntityId, notification.getRelatedEntityId());
        assertNotNull(notification.getCreatedAt());
        assertFalse(notification.isRead());
    }

    @Test
    void createShouldAllowNullRelatedEntityId() {
        // Arrange
        UserId userId = UserId.create();

        // Act
        Notification notification = Notification.create(
                userId,
                null,
                NotificationType.ACHIEVEMENT,
                "Achievement Unlocked",
                "You earned First Win!",
                null);

        // Assert
        assertNull(notification.getRelatedEntityId());
    }

    @Test
    void createShouldThrowWhenUserIdIsNull() {
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> Notification.create(null, null, NotificationType.FRIEND_REQUEST, "Title", "Message", null));
    }

    @Test
    void createShouldThrowWhenTypeIsNull() {
        // Arrange
        UserId userId = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> Notification.create(userId, null, null, "Title", "Message", null));
    }

    @Test
    void createShouldThrowWhenTitleIsBlank() {
        // Arrange
        UserId userId = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> Notification.create(userId, null, NotificationType.FRIEND_REQUEST, "", "Message", null));
    }

    @Test
    void createShouldThrowWhenMessageIsBlank() {
        // Arrange
        UserId userId = UserId.create();

        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> Notification.create(userId, null, NotificationType.FRIEND_REQUEST, "Title", "", null));
    }

    // endregion

    // region MarkAsRead

    @Test
    void markAsReadShouldSetReadToTrue() {
        // Arrange
        UserId userId = UserId.create();
        Notification notification = Notification.create(
                userId,
                null,
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null);

        assertFalse(notification.isRead());

        // Act
        notification.markAsRead();

        // Assert
        assertTrue(notification.isRead());
    }

    // endregion
}
