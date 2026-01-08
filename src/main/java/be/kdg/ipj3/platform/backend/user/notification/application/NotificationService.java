package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.common.application.email.EmailService;
import be.kdg.ipj3.platform.backend.common.application.email.templatedata.NotificationEmailTemplateData;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticDto;
import be.kdg.ipj3.platform.backend.user.api.dtos.CosmeticTypeDto;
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
    private static final String PLATFORM_URL = "https://stoom.nichola.app";

    private final NotificationRepository notificationRepository;
    private final WebSocketMessagePublisher webSocketMessagePublisher;
    private final UserApi userApi;
    private final UserCosmeticApi userCosmeticApi;
    private final EmailService emailService;
    private final GameApi gameApi;
    private final PublicFileManager publicFileManager;

    public NotificationService(
            NotificationRepository notificationRepository,
            WebSocketMessagePublisher webSocketMessagePublisher,
            UserApi userApi,
            UserCosmeticApi userCosmeticApi,
            EmailService emailService,
            GameApi gameApi,
            PublicFileManager publicFileManager) {
        this.notificationRepository = notificationRepository;
        this.webSocketMessagePublisher = webSocketMessagePublisher;
        this.userApi = userApi;
        this.userCosmeticApi = userCosmeticApi;
        this.emailService = emailService;
        this.gameApi = gameApi;
        this.publicFileManager = publicFileManager;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDto createNotification(
            UserId userId,
            UserId senderUserId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId) {
        return createNotification(userId, senderUserId, type, title, message, relatedEntityId, null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public NotificationDto createNotification(
            UserId userId,
            UserId senderUserId,
            NotificationType type,
            String title,
            String message,
            String relatedEntityId,
            String imageUrl) {
        Notification notification = Notification.create(
                userId,
                senderUserId,
                type,
                title,
                message,
                relatedEntityId);

        notificationRepository.save(notification);
        log.info("Created notification for user {} with type {}", userId.id(), type);

        // If imageUrl is provided, use it directly; otherwise enrich at read time
        NotificationDto dto = imageUrl != null
                ? NotificationDto.from(notification, imageUrl, null)
                : enrichNotification(notification);

        // Push to WebSocket if user allows in-app notifications
        if (userApi.allowsInAppNotifications(userId)) {
            webSocketMessagePublisher.publish(
                    WebSocketTopics.userNotifications(userId.id()),
                    dto);
            log.debug("Pushed notification to WebSocket for user {}", userId.id());
        } else {
            log.debug("Skipped WebSocket push for user {} due to preferences", userId.id());
        }

        // Send email if user allows email notifications
        if (userApi.allowsEmailNotifications(userId)) {
            sendNotificationEmail(userId, title, message, type);
        } else {
            log.debug("Skipped email for user {} due to preferences", userId.id());
        }

        return dto;
    }

    private void sendNotificationEmail(UserId userId, String title, String message, NotificationType type) {
        String email = userApi.getEmailForUser(userId);
        var user = userApi.getUserById(userId.id());

        var templateData = new NotificationEmailTemplateData(
                user.firstName(),
                title,
                message,
                type.name(),
                PLATFORM_URL);

        emailService.sendNotificationEmail(email, templateData);
        log.debug("Sent notification email to user {}", userId.id());
    }

    public List<NotificationDto> getNotificationsForUser(UserId userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::enrichNotification)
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

        return enrichNotification(notification);
    }

    /**
     * Enriches a notification with image and optional border frame.
     * For FRIEND_REQUEST and LOBBY_INVITE: uses sender's avatar and frame.
     * For ACHIEVEMENT: looks up achievement icon from game.
     * For GAME_ADDED: looks up game cover image.
     */
    private NotificationDto enrichNotification(Notification notification) {
        String imageUrl = null;
        String imageFrameUrl = null;

        // For notifications triggered by another user, show their avatar
        if (notification.getSenderUserId() != null) {
            var sender = userApi.getUserById(notification.getSenderUserId().id());
            if (sender != null && sender.avatarUrl() != null) {
                // Convert relative avatar path to full GCS URL
                imageUrl = publicFileManager.getPublicUrl(sender.avatarUrl());
            }
            imageFrameUrl = userCosmeticApi
                    .getActiveUserCosmeticOfType(notification.getSenderUserId(), CosmeticTypeDto.AVATAR_FRAME)
                    .map(CosmeticDto::imageUrl)
                    .orElse(null);
        } else {
            // For self-triggered notifications, look up appropriate images
            imageUrl = lookupImageForNotification(notification);
        }

        return NotificationDto.from(notification, imageUrl, imageFrameUrl);
    }

    /**
     * Looks up the appropriate image URL for self-triggered notifications.
     */
    private String lookupImageForNotification(Notification notification) {
        try {
            switch (notification.getType()) {
                case ACHIEVEMENT -> {
                    return lookupAchievementIcon(notification.getRelatedEntityId());
                }
                case GAME_ADDED -> {
                    GameDto game = gameApi.getGameById(new GameId(notification.getRelatedEntityId()));
                    if (game != null && game.gameSpecs() != null) {
                        return game.gameSpecs().coverImageUrl();
                    }
                }
                default -> {
                    return null;
                }
            }
        } catch (Exception e) {
            log.warn("Failed to look up image for notification {}: {}", notification.getId().id(), e.getMessage());
        }
        return null;
    }

    private String lookupAchievementIcon(String relatedEntityId) {
        if (relatedEntityId == null) {
            return null;
        }

        try {
            if (relatedEntityId.contains(":")) {
                String[] parts = relatedEntityId.split(":", 2);
                String gameId = parts[0];
                String achievementId = parts[1];

                GameDto game = gameApi.getGameById(new GameId(gameId));
                if (game != null) {
                    return game.achievements().stream()
                            .filter(a -> a.id().equals(achievementId))
                            .map(a -> a.iconUrl())
                            .findFirst()
                            .orElse(null);
                }
            } else {
                log.debug("Legacy achievement notification format - cannot look up icon for achievementId: {}",
                        relatedEntityId);
            }
        } catch (Exception e) {
            log.warn("Failed to lookup achievement icon for {}: {}", relatedEntityId, e.getMessage());
        }
        return null;
    }
}
