package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.common.application.email.EmailService;
import be.kdg.ipj3.platform.backend.common.application.email.templatedata.NotificationEmailTemplateData;
import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.files.PublicFileManager;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserCosmeticApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.dtos.UserDto;
import be.kdg.ipj3.platform.backend.user.profile.api.web.dtos.ProfileDto;
import be.kdg.ipj3.platform.backend.user.profile.domain.Visibility;
import be.kdg.ipj3.platform.backend.user.notification.application.dto.NotificationDto;
import be.kdg.ipj3.platform.backend.user.notification.domain.Notification;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationId;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationRepository;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private WebSocketMessagePublisher webSocketMessagePublisher;

    @Mock
    private UserApi userApi;

    @Mock
    private UserCosmeticApi userCosmeticApi;

    @Mock
    private EmailService emailService;

    @Mock
    private GameApi gameApi;

    @Mock
    private PublicFileManager publicFileManager;

    private NotificationService sut;

    private UserId aliceId;
    private UserId bobId;

    @BeforeEach
    void setup() {
        aliceId = new UserId(UUID.randomUUID());
        bobId = new UserId(UUID.randomUUID());

        sut = new NotificationService(
                notificationRepository,
                webSocketMessagePublisher,
                userApi,
                userCosmeticApi,
                emailService,
                gameApi,
                publicFileManager);

        // Default stub for user enrichment (can be overridden in specific tests)
        lenient().when(userApi.getUserById(any(UUID.class))).thenAnswer(invocation -> {
            UUID userId = invocation.getArgument(0);
            ProfileDto profileDto = new ProfileDto(
                    "https://storage.googleapis.com/stoom-images/avatars/test.png", "Bio",
                    "banner.png", Visibility.PRIVATE, Visibility.PRIVATE);
            return new UserDto(userId, "test@example.com", "testuser", "Test", "User", profileDto, 100,
                    "frame.png", true, true);
        });
        lenient().when(userCosmeticApi.getActiveUserCosmeticOfType(any(), any()))
                .thenReturn(java.util.Optional.empty());
        // Default stub for PublicFileManager - convert path to full URL
        lenient().when(publicFileManager.getPublicUrl(any(String.class))).thenAnswer(invocation -> {
            String path = invocation.getArgument(0);
            return "https://storage.googleapis.com/stoom-images/" + path;
        });
    }

    // region createNotification

    @Test
    void createNotificationShouldSaveAndReturnDto() {
        // Arrange
        String title = "New Friend Request";
        String message = "Bob wants to add you as a friend";
        String relatedEntityId = "friend-request-123";

        given(userApi.allowsInAppNotifications(aliceId)).willReturn(true);
        given(userApi.allowsEmailNotifications(aliceId)).willReturn(false);
        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        // Act
        NotificationDto result = sut.createNotification(
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                title,
                message,
                relatedEntityId);

        // Assert
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.getUserId()).isEqualTo(aliceId);
        assertThat(saved.getType()).isEqualTo(NotificationType.FRIEND_REQUEST);
        assertThat(saved.getTitle()).isEqualTo(title);
        assertThat(saved.getMessage()).isEqualTo(message);
        assertThat(saved.getRelatedEntityId()).isEqualTo(relatedEntityId);
        assertThat(saved.isRead()).isFalse();

        assertThat(result.userId()).isEqualTo(aliceId.id());
        assertThat(result.type()).isEqualTo(NotificationType.FRIEND_REQUEST);
    }

    @Test
    void createNotificationShouldPublishToWebSocketWhenEnabled() {
        // Arrange
        String expectedTopic = "/topic/notifications." + aliceId.id();
        given(userApi.allowsInAppNotifications(aliceId)).willReturn(true);
        given(userApi.allowsEmailNotifications(aliceId)).willReturn(false);

        // Act
        sut.createNotification(
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null);

        // Assert
        verify(webSocketMessagePublisher).publish(eq(expectedTopic), any(NotificationDto.class));
    }

    @Test
    void createNotificationShouldNotPublishToWebSocketWhenDisabled() {
        // Arrange
        given(userApi.allowsInAppNotifications(aliceId)).willReturn(false);
        given(userApi.allowsEmailNotifications(aliceId)).willReturn(false);

        // Act
        sut.createNotification(
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null);

        // Assert
        verify(webSocketMessagePublisher, never()).publish(anyString(), any());
        verify(notificationRepository).save(any()); // Should still save to DB
    }

    @Test
    void createNotificationShouldSendEmailWhenEmailNotificationsEnabled() {
        // Arrange
        given(userApi.allowsInAppNotifications(aliceId)).willReturn(false);
        given(userApi.allowsEmailNotifications(aliceId)).willReturn(true);
        given(userApi.getEmailForUser(aliceId)).willReturn("alice@example.com");
        given(userApi.getUserById(aliceId.id())).willReturn(
                new UserDto(aliceId.id(), "alice@example.com", "alice", "Alice", "Smith", null, 500,
                        null, false, false));

        // Act
        sut.createNotification(
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Friend Request",
                "Bob sent you a friend request",
                null);

        // Assert
        ArgumentCaptor<NotificationEmailTemplateData> templateCaptor = ArgumentCaptor
                .forClass(NotificationEmailTemplateData.class);
        verify(emailService).sendNotificationEmail(eq("alice@example.com"), templateCaptor.capture());

        NotificationEmailTemplateData sentData = templateCaptor.getValue();
        assertThat(sentData.recipientName()).isEqualTo("Alice");
        assertThat(sentData.notificationTitle()).isEqualTo("Friend Request");
        assertThat(sentData.notificationMessage()).isEqualTo("Bob sent you a friend request");
        assertThat(sentData.notificationType()).isEqualTo("FRIEND_REQUEST");
    }

    @Test
    void createNotificationShouldNotSendEmailWhenEmailNotificationsDisabled() {
        // Arrange
        given(userApi.allowsInAppNotifications(aliceId)).willReturn(true);
        given(userApi.allowsEmailNotifications(aliceId)).willReturn(false);

        // Act
        sut.createNotification(
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null);

        // Assert
        verify(emailService, never()).sendNotificationEmail(anyString(), any());
    }

    // endregion

    // region getNotificationsForUser

    @Test
    void getNotificationsForUserShouldReturnOrderedList() {
        // Arrange
        Notification n1 = new Notification(
                NotificationId.create(),
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title 1",
                "Message 1",
                null,
                LocalDateTime.now().minusHours(1),
                false);
        Notification n2 = new Notification(
                NotificationId.create(),
                aliceId,
                null, // self-triggered
                NotificationType.ACHIEVEMENT,
                "Title 2",
                "Message 2",
                null,
                LocalDateTime.now(),
                true);

        given(notificationRepository.findByUserIdOrderByCreatedAtDesc(aliceId))
                .willReturn(List.of(n2, n1)); // Newest first

        // Act
        List<NotificationDto> result = sut.getNotificationsForUser(aliceId);

        // Assert
        assertThat(result).hasSize(2);
        assertThat(result.get(0).type()).isEqualTo(NotificationType.ACHIEVEMENT);
        assertThat(result.get(1).type()).isEqualTo(NotificationType.FRIEND_REQUEST);
    }

    @Test
    void getNotificationsForUserShouldReturnEmptyListWhenNone() {
        // Arrange
        given(notificationRepository.findByUserIdOrderByCreatedAtDesc(aliceId))
                .willReturn(List.of());

        // Act
        List<NotificationDto> result = sut.getNotificationsForUser(aliceId);

        // Assert
        assertThat(result).isEmpty();
    }

    // endregion

    // region getUnreadCount

    @Test
    void getUnreadCountShouldReturnCount() {
        // Arrange
        given(notificationRepository.countUnreadByUserId(aliceId)).willReturn(5L);

        // Act
        long result = sut.getUnreadCount(aliceId);

        // Assert
        assertThat(result).isEqualTo(5L);
    }

    // endregion

    // region markAsRead

    @Test
    void markAsReadShouldUpdateAndSaveNotification() {
        // Arrange
        NotificationId notificationId = NotificationId.create();
        Notification notification = new Notification(
                notificationId,
                aliceId,
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null,
                LocalDateTime.now(),
                false);

        given(notificationRepository.findById(notificationId))
                .willReturn(Optional.of(notification));

        ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

        // Act
        NotificationDto result = sut.markAsRead(notificationId, aliceId);

        // Assert
        verify(notificationRepository).save(captor.capture());
        Notification saved = captor.getValue();

        assertThat(saved.isRead()).isTrue();
        assertThat(result.read()).isTrue();
    }

    @Test
    void markAsReadShouldThrowWhenNotificationNotFound() {
        // Arrange
        NotificationId notificationId = NotificationId.create();

        given(notificationRepository.findById(notificationId))
                .willReturn(Optional.empty());

        // Act + Assert
        assertThatThrownBy(() -> sut.markAsRead(notificationId, aliceId))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void markAsReadShouldThrowWhenUserDoesNotOwnNotification() {
        // Arrange
        NotificationId notificationId = NotificationId.create();
        Notification notification = new Notification(
                notificationId,
                aliceId, // Owned by Alice
                bobId, // sender
                NotificationType.FRIEND_REQUEST,
                "Title",
                "Message",
                null,
                LocalDateTime.now(),
                false);

        given(notificationRepository.findById(notificationId))
                .willReturn(Optional.of(notification));

        // Act + Assert - Bob tries to mark Alice's notification
        assertThatThrownBy(() -> sut.markAsRead(notificationId, bobId))
                .isInstanceOf(ForbiddenException.class)
                .hasMessageContaining("own notifications");
    }

    // endregion
}
