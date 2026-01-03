package be.kdg.ipj3.platform.backend.user.notification.domain;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

@AggregateRoot
public class Notification {

    private final NotificationId id;
    private final UserId userId;
    private final NotificationType type;
    private final String title;
    private final String message;
    private final String relatedEntityId;
    private final LocalDateTime createdAt;
    private boolean read;

    public Notification(
            NotificationId id,
            UserId userId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId,
            LocalDateTime createdAt,
            boolean read) {
        Assert.notNull(id, "id must not be null");
        Assert.notNull(userId, "userId must not be null");
        Assert.notNull(type, "type must not be null");
        Assert.hasText(title, "title must not be blank");
        Assert.hasText(message, "message must not be blank");
        Assert.notNull(createdAt, "createdAt must not be null");

        this.id = id;
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.relatedEntityId = relatedEntityId;
        this.createdAt = createdAt;
        this.read = read;
    }


    public static Notification create(
            UserId userId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId) {
        return new Notification(
                NotificationId.create(),
                userId,
                type,
                title,
                message,
                relatedEntityId,
                LocalDateTime.now(),
                false);
    }


    public void markAsRead() {
        this.read = true;
    }

    // Getters

    public NotificationId getId() {
        return id;
    }

    public UserId getUserId() {
        return userId;
    }

    public NotificationType getType() {
        return type;
    }

    public String getTitle() {
        return title;
    }

    public String getMessage() {
        return message;
    }

    public String getRelatedEntityId() {
        return relatedEntityId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return read;
    }
}
