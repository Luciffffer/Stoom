package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.events.AchievementAssignedEvent;
import be.kdg.ipj3.platform.backend.game.api.events.GameAddedToLibraryEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.FriendInvitedToLobbyEvent;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.events.FriendRequestSentEvent;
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

    @Mock
    private GameApi gameApi;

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

    // ===== FriendInvitedToLobbyEvent Tests =====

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
                any(),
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
                any(),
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
                any(),
                any(NotificationType.class),
                any(String.class),
                messageCaptor.capture(),
                any(String.class));

        assertThat(messageCaptor.getValue()).contains(inviterUsername);
    }

    @Test
    void handleFriendInvitedToLobbyShouldSetRelatedEntityIdToInviteCode() {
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
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                relatedEntityIdCaptor.capture());

        assertThat(relatedEntityIdCaptor.getValue()).isEqualTo(inviteCode);
    }

    // ===== FriendRequestSentEvent Tests =====

    @Test
    void handleFriendRequestSentShouldCreateNotificationForReceiver() {
        // Arrange
        UUID friendRequestId = UUID.randomUUID();
        UUID senderId = UUID.randomUUID();
        String senderUsername = "jiri";
        UUID receiverId = UUID.randomUUID();

        FriendRequestSentEvent event = new FriendRequestSentEvent(
                friendRequestId,
                senderId,
                senderUsername,
                receiverId);

        ArgumentCaptor<UserId> userIdCaptor = ArgumentCaptor.forClass(UserId.class);

        // Act
        sut.handleFriendRequestSent(event);

        // Assert
        verify(notificationService).createNotification(
                userIdCaptor.capture(),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                any(String.class));

        assertThat(userIdCaptor.getValue().id()).isEqualTo(receiverId);
    }

    @Test
    void handleFriendRequestSentShouldUseCorrectNotificationType() {
        // Arrange
        FriendRequestSentEvent event = new FriendRequestSentEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                "jiri",
                UUID.randomUUID());

        // Act
        sut.handleFriendRequestSent(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                eq(NotificationType.FRIEND_REQUEST),
                any(String.class),
                any(String.class),
                any(String.class));
    }

    @Test
    void handleFriendRequestSentShouldIncludeSenderUsernameInMessage() {
        // Arrange
        String senderUsername = "jiri";
        FriendRequestSentEvent event = new FriendRequestSentEvent(
                UUID.randomUUID(),
                UUID.randomUUID(),
                senderUsername,
                UUID.randomUUID());

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleFriendRequestSent(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                messageCaptor.capture(),
                any(String.class));

        assertThat(messageCaptor.getValue()).contains(senderUsername);
    }

    @Test
    void handleFriendRequestSentShouldSetRelatedEntityIdToFriendRequestId() {
        // Arrange
        UUID friendRequestId = UUID.randomUUID();
        FriendRequestSentEvent event = new FriendRequestSentEvent(
                friendRequestId,
                UUID.randomUUID(),
                "jiri",
                UUID.randomUUID());

        ArgumentCaptor<String> relatedEntityIdCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleFriendRequestSent(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                relatedEntityIdCaptor.capture());

        assertThat(relatedEntityIdCaptor.getValue()).isEqualTo(friendRequestId.toString());
    }

    // ===== GameAddedToLibraryEvent Tests =====

    @Test
    void handleGameAddedToLibraryShouldCreateNotificationForUser() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String gameId = "tictactoe";
        String gameName = "Tic Tac Toe";
        UUID orderId = UUID.randomUUID();

        GameAddedToLibraryEvent event = new GameAddedToLibraryEvent(
                userId,
                gameId,
                gameName,
                orderId);

        ArgumentCaptor<UserId> userIdCaptor = ArgumentCaptor.forClass(UserId.class);

        // Act
        sut.handleGameAddedToLibrary(event);

        // Assert
        verify(notificationService).createNotification(
                userIdCaptor.capture(),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                any(String.class),
                any());

        assertThat(userIdCaptor.getValue().id()).isEqualTo(userId);
    }

    @Test
    void handleGameAddedToLibraryShouldUseCorrectNotificationType() {
        // Arrange
        GameAddedToLibraryEvent event = new GameAddedToLibraryEvent(
                UUID.randomUUID(),
                "tictactoe",
                "Tic Tac Toe",
                UUID.randomUUID());

        // Act
        sut.handleGameAddedToLibrary(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                eq(NotificationType.GAME_ADDED),
                any(String.class),
                any(String.class),
                any(String.class),
                any());
    }

    @Test
    void handleGameAddedToLibraryShouldIncludeGameNameInMessage() {
        // Arrange
        String gameName = "Tic Tac Toe";
        GameAddedToLibraryEvent event = new GameAddedToLibraryEvent(
                UUID.randomUUID(),
                "tictactoe",
                gameName,
                UUID.randomUUID());

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleGameAddedToLibrary(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                messageCaptor.capture(),
                any(String.class),
                any());

        assertThat(messageCaptor.getValue()).contains(gameName);
    }

    @Test
    void handleGameAddedToLibraryShouldSetRelatedEntityIdToGameId() {
        // Arrange
        String gameId = "tictactoe";
        GameAddedToLibraryEvent event = new GameAddedToLibraryEvent(
                UUID.randomUUID(),
                gameId,
                "Tic Tac Toe",
                UUID.randomUUID());

        ArgumentCaptor<String> relatedEntityIdCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleGameAddedToLibrary(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                relatedEntityIdCaptor.capture(),
                any());

        assertThat(relatedEntityIdCaptor.getValue()).isEqualTo(gameId);
    }

    // ===== AchievementAssignedEvent Tests =====

    @Test
    void handleAchievementAssignedShouldCreateNotificationForUser() {
        // Arrange
        UUID userId = UUID.randomUUID();
        String achievementId = "first-win";
        String achievementName = "First Win";
        String gameId = "tictactoe";
        int rewardTokens = 100;

        AchievementAssignedEvent event = new AchievementAssignedEvent(
                userId,
                achievementId,
                achievementName,
                gameId,
                rewardTokens);

        ArgumentCaptor<UserId> userIdCaptor = ArgumentCaptor.forClass(UserId.class);

        // Act
        sut.handleAchievementAssigned(event);

        // Assert
        verify(notificationService).createNotification(
                userIdCaptor.capture(),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                any(String.class),
                any());

        assertThat(userIdCaptor.getValue().id()).isEqualTo(userId);
    }

    @Test
    void handleAchievementAssignedShouldUseCorrectNotificationType() {
        // Arrange
        AchievementAssignedEvent event = new AchievementAssignedEvent(
                UUID.randomUUID(),
                "first-win",
                "First Win",
                "tictactoe",
                100);

        // Act
        sut.handleAchievementAssigned(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                eq(NotificationType.ACHIEVEMENT),
                any(String.class),
                any(String.class),
                any(String.class),
                any());
    }

    @Test
    void handleAchievementAssignedShouldIncludeAchievementNameAndTokensInMessage() {
        // Arrange
        String achievementName = "First Win";
        int rewardTokens = 100;
        AchievementAssignedEvent event = new AchievementAssignedEvent(
                UUID.randomUUID(),
                "first-win",
                achievementName,
                "tictactoe",
                rewardTokens);

        ArgumentCaptor<String> messageCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleAchievementAssigned(event);

        // Assert
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                messageCaptor.capture(),
                any(String.class),
                any());

        assertThat(messageCaptor.getValue()).contains(achievementName);
        assertThat(messageCaptor.getValue()).contains("100");
        assertThat(messageCaptor.getValue()).contains("tokens");
    }

    @Test
    void handleAchievementAssignedShouldSetRelatedEntityIdToGameIdAndAchievementId() {
        // Arrange
        String achievementId = "first-win";
        String gameId = "tictactoe";
        AchievementAssignedEvent event = new AchievementAssignedEvent(
                UUID.randomUUID(),
                achievementId,
                "First Win",
                gameId,
                100);

        ArgumentCaptor<String> relatedEntityIdCaptor = ArgumentCaptor.forClass(String.class);

        // Act
        sut.handleAchievementAssigned(event);

        // Assert - relatedEntityId should be "gameId:achievementId" format
        verify(notificationService).createNotification(
                any(UserId.class),
                any(),
                any(NotificationType.class),
                any(String.class),
                any(String.class),
                relatedEntityIdCaptor.capture(),
                any());

        assertThat(relatedEntityIdCaptor.getValue()).isEqualTo(gameId + ":" + achievementId);
    }
}
