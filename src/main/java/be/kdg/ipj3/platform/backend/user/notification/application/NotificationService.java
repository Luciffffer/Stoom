package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.notification.application.dto.NotificationDto;
import be.kdg.ipj3.platform.backend.user.notification.domain.Notification;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationRepository;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);
    private final NotificationRepository notificationRepository;
    private final WebSocketMessagePublisher webSocketMessagePublisher;
    private final UserApi userApi;

    public NotificationService(
            NotificationRepository notificationRepository,
            WebSocketMessagePublisher webSocketMessagePublisher,
            UserApi userApi) {
        this.notificationRepository = notificationRepository;
        this.webSocketMessagePublisher = webSocketMessagePublisher;
        this.userApi = userApi;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDto createNotification(
            UserId userId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId) {
        Notification notification = Notification.create(
                userId,
                type,
                title,
                message,
                relatedEntityId);

        notificationRepository.save(notification);
        log.info("Created notification for user {} with type {}", userId.id(), type);

        NotificationDto dto = NotificationDto.from(notification);

        if (userApi.allowsInAppNotifications(userId)) {
            webSocketMessagePublisher.publish(
                    WebSocketTopics.userNotifications(userId.id()),
                    dto);
            log.debug("Pushed notification to WebSocket for user {}", userId.id());
        } else {
            log.debug("Skipped WebSocket push for user {} due to preferences", userId.id());
        }

        return dto;
    }

    public List<NotificationDto> getNotificationsForUser(UserId userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(NotificationDto::from)
                .toList();
    }

    public long getUnreadCount(UserId userId) {
        return notificationRepository.countUnreadByUserId(userId);
    }

    public NotificationDto markAsRead(NotificationId notificationId, UserId actingUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(notificationId::notFound);

        if (!notification.getUserId().equals(actingUserId)) {
            throw new ForbiddenException("You can only update your own notifications");
        }

        notification.markAsRead();
        notificationRepository.save(notification);

        log.info("Marked notification {} as read for user {}", notificationId.id(), actingUserId.id());

        return NotificationDto.from(notification);
    }
}
