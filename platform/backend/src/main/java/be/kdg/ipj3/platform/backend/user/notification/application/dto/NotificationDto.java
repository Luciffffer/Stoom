package be.kdg.ipj3.platform.backend.user.notification.application.dto;

import be.kdg.ipj3.platform.backend.user.notification.domain.Notification;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;

import java.time.LocalDateTime;
import java.util.UUID;

public record NotificationDto(
        UUID id,
        UUID userId,
        NotificationType type,
        String title,
        String message,
        String relatedEntityId,
        LocalDateTime createdAt,
        boolean read,
        String imageUrl,
        String imageFrameUrl) {

    public static NotificationDto from(Notification notification, String imageUrl, String imageFrameUrl) {
        return new NotificationDto(
                notification.getId().id(),
                notification.getUserId().id(),
                notification.getType(),
                notification.getTitle(),
                notification.getMessage(),
                notification.getRelatedEntityId(),
                notification.getCreatedAt(),
                notification.isRead(),
                imageUrl,
                imageFrameUrl);
    }
}
