package be.kdg.ipj3.platform.backend.user.notification.infrastructure.persistence.jpa;

import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.notification.domain.Notification;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "notifications")
public class JpaNotificationEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private NotificationType type;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, length = 1000)
    private String message;

    @Column
    private String relatedEntityId;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private boolean read;

    protected JpaNotificationEntity() {
    } // Required by JPA

    public JpaNotificationEntity(
            UUID id,
            UUID userId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId,
            LocalDateTime createdAt,
            boolean read) {
        this.id = id;
        this.userId = userId;
        this.type = type;
        this.title = title;
        this.message = message;
        this.relatedEntityId = relatedEntityId;
        this.createdAt = createdAt;
        this.read = read;
    }

    public static JpaNotificationEntity fromDomain(Notification notification) {
        return new JpaNotificationEntity(
                notification.getId().id(),
                notification.getUserId().id(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getRelatedEntityId(),
                notification.getCreatedAt(),
                notification.isRead());
    }

    public Notification toDomain() {
        return new Notification(
                new NotificationId(id),
                new UserId(userId),
                type,
                title,
                message,
                relatedEntityId,
                createdAt,
                read);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public boolean isRead() {
        return read;
    }
}
