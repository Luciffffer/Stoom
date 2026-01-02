package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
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
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

        @Mock
        private NotificationRepository notificationRepository;

        @Mock
        private WebSocketMessagePublisher webSocketMessagePublisher;

        @InjectMocks
        private NotificationService sut;

        private UserId aliceId;
        private UserId bobId;

        @BeforeEach
        void setup() {
                aliceId = new UserId(UUID.randomUUID());
                bobId = new UserId(UUID.randomUUID());
        }

        // region createNotification

        @Test
        void createNotificationShouldSaveAndReturnDto() {
                // Arrange
                String title = "New Friend Request";
                String message = "Bob wants to add you as a friend";
                String relatedEntityId = "friend-request-123";

                ArgumentCaptor<Notification> captor = ArgumentCaptor.forClass(Notification.class);

                // Act
                NotificationDto result = sut.createNotification(
                                aliceId,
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
        void createNotificationShouldPublishToWebSocket() {
                // Arrange
                String expectedTopic = "/topic/notifications." + aliceId.id();

                // Act
                sut.createNotification(
                                aliceId,
                                NotificationType.FRIEND_REQUEST,
                                "Title",
                                "Message",
                                null);

                // Assert
                verify(webSocketMessagePublisher).publish(eq(expectedTopic), any(NotificationDto.class));
        }

        // endregion

        // region getNotificationsForUser

        @Test
        void getNotificationsForUserShouldReturnOrderedList() {
                // Arrange
                Notification n1 = new Notification(
                                NotificationId.create(),
                                aliceId,
                                NotificationType.FRIEND_REQUEST,
                                "Title 1",
                                "Message 1",
                                null,
                                LocalDateTime.now().minusHours(1),
                                false);
                Notification n2 = new Notification(
                                NotificationId.create(),
                                aliceId,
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
