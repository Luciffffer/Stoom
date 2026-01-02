package be.kdg.ipj3.platform.backend.user.notification.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.notification.application.dto.NotificationDto;
import be.kdg.ipj3.platform.backend.user.notification.api.dto.UpdateNotificationDto;
import be.kdg.ipj3.platform.backend.user.notification.application.NotificationService;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/notifications")
public class NotificationRestController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final NotificationService notificationService;

    public NotificationRestController(
            AuthenticatedUserProvider authenticatedUserProvider,
            NotificationService notificationService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.notificationService = notificationService;
    }

    @GetMapping
    public ResponseEntity<List<NotificationDto>> getNotifications() {
        UserId userId = new UserId(authenticatedUserProvider.getUserId());
        List<NotificationDto> notifications = notificationService.getNotificationsForUser(userId);
        return ResponseEntity.ok(notifications);
    }

    @GetMapping("/unread/count")
    public ResponseEntity<UnreadCountResponse> getUnreadCount() {
        UserId userId = new UserId(authenticatedUserProvider.getUserId());
        long count = notificationService.getUnreadCount(userId);
        return ResponseEntity.ok(new UnreadCountResponse(count));
    }

    @PatchMapping("/{notificationId}")
    public ResponseEntity<NotificationDto> updateNotification(
            @PathVariable UUID notificationId,
            @RequestBody UpdateNotificationDto dto) {
        UserId actingUser = new UserId(authenticatedUserProvider.getUserId());

        if (dto.read()) {
            NotificationDto updated = notificationService.markAsRead(
                    new NotificationId(notificationId),
                    actingUser);
            return ResponseEntity.ok(updated);
        }

        // Curently only supporting mark as read !!!
        return ResponseEntity.badRequest().build();
    }

    public record UnreadCountResponse(long count) {
    }
}
