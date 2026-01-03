package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.FriendInvitedToLobbyEvent;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class NotificationEventListenerTest {

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private NotificationEventListener sut;

    private UUID inviterId;
    private UUID invitedUserId;
    private LobbyId lobbyId;
    private GameId gameId;
    private String inviterUsername;
    private String inviteCode;

    @BeforeEach
    void setup() {
        inviterId = UUID.randomUUID();
        invitedUserId = UUID.randomUUID();
        lobbyId = LobbyId.create();
        gameId = new GameId(UUID.randomUUID().toString());
        inviterUsername = "siebe";
        inviteCode = "ABC12345";
    }

    @Test
    void handleFriendInvitedToLobbyShouldCreateNotificationForInvitedUser() {
        // Arrange
        FriendInvitedToLobbyEvent event = new FriendInvitedToLobbyEvent(
                inviterId,
                inviterUsername,
                invitedUserId,
                lobbyId,
                gameId,
                inviteCode);

        ArgumentCaptor<UserId> userIdCaptor = ArgumentCaptor.forClass(UserId.class);

        // Act
        sut.handleFriendInvitedToLobby(event);

        // Assert
        verify(notificationService).createNotification(
                userIdCaptor.capture(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                any(String.class));

        assertThat(userIdCaptor.getValue().id()).isEqualTo(invitedUserId);
    }

    @Test
    void handleFriendInvitedToLobbyShouldUseCorrectNotificationType() {
        // Arrange
        FriendInvitedToLobbyEvent event = new FriendInvitedToLobbyEvent(
                inviterId,
                inviterUsername,
                invitedUserId,
                lobbyId,
                gameId,
                inviteCode);

        // Act
        sut.handleFriendInvitedToLobby(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                eq(NotificationType.LOBBY_INVITE),
                any(String.class),
                any(String.class),
                any(String.class));
    }

    @Test
    void handleFriendInvitedToLobbyShouldIncludeInviterUsernameInMessage() {
        // Arrange
        FriendInvitedToLobbyEvent event = new FriendInvitedToLobbyEvent(
                inviterId,
                inviterUsername,
                invitedUserId,
                lobbyId,
                gameId,
                inviteCode);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleFriendInvitedToLobby(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(NotificationType.class),
                any(String.class),
                messageCaptor.capture(),
                any(String.class));

        assertThat(messageCaptor.getValue()).contains(inviterUsername);
    }

    @Test
    void handleFriendInvitedToLobbyShouldSetRelatedEntityIdToLobbyId() {
        // Arrange
        FriendInvitedToLobbyEvent event = new FriendInvitedToLobbyEvent(
                inviterId,
                inviterUsername,
                invitedUserId,
                lobbyId,
                gameId,
                inviteCode);

        ArgumentCaptor<String> relatedEntityIdCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleFriendInvitedToLobby(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                relatedEntityIdCaptor.capture());

        assertThat(relatedEntityIdCaptor.getValue()).isEqualTo(inviteCode);
    }
}
