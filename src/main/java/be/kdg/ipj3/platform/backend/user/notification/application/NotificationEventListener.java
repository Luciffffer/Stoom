package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.game.api.GameApi;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.api.dtos.GameDto;
import be.kdg.ipj3.platform.backend.game.api.events.AchievementAssignedEvent;
import be.kdg.ipj3.platform.backend.game.api.events.GameAddedToLibraryEvent;
import be.kdg.ipj3.platform.backend.lobby.FriendInvitedToLobbyEvent;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.events.FriendRequestSentEvent;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * Note: We don't use @TransactionalEventListener because Spring Modulith tries
 * to log these events in a DB table with a 255-character limit, which fails
 * for our larger event objects. We do it manually with TransactionSynchronizationManager.
 */
@Service
public class NotificationEventListener {

    private static final Logger log = LogManager.getLogger(NotificationEventListener.class);
    private final NotificationService notificationService;
    private final GameApi gameApi;

    public NotificationEventListener(NotificationService notificationService, GameApi gameApi) {
        this.notificationService = notificationService;
        this.gameApi = gameApi;
    }

    @EventListener
    public void handleFriendInvitedToLobby(FriendInvitedToLobbyEvent event) {
        log.info("Handling FriendInvitedToLobbyEvent: {} invited {} to lobby {}",
                event.getInviterUsername(),
                event.getInvitedUserId(),
                event.getLobbyId().id());

        executeAfterCommit(() -> notificationService.createNotification(
                new UserId(event.getInvitedUserId()),
                new UserId(event.getInviterId()),
                NotificationType.LOBBY_INVITE,
                "Lobby Invite",
                event.getInviterUsername() + " has invited you to join their lobby",
                event.getInviteCode()));
    }

    @EventListener
    public void handleFriendRequestSent(FriendRequestSentEvent event) {
        log.info("Handling FriendRequestSentEvent: {} sent friend request to {}",
                event.getSenderUsername(),
                event.getReceiverId());

        executeAfterCommit(() -> notificationService.createNotification(
                new UserId(event.getReceiverId()),
                new UserId(event.getSenderId()),
                NotificationType.FRIEND_REQUEST,
                "Friend Request",
                event.getSenderUsername() + " sent you a friend request",
                event.getFriendRequestId().toString()));
    }

    @EventListener
    public void handleGameAddedToLibrary(GameAddedToLibraryEvent event) {
        log.info("Handling GameAddedToLibraryEvent: game {} added to library for user {}",
                event.getGameName(),
                event.getUserId());

        // Look up the game cover image
        String coverImageUrl = null;
        try {
            GameDto game = gameApi.getGameById(new GameId(event.getGameId()));
            if (game != null && game.gameSpecs() != null) {
                coverImageUrl = game.gameSpecs().coverImageUrl();
            }
        } catch (Exception e) {
            log.warn("Failed to look up game cover for {}: {}", event.getGameId(), e.getMessage());
        }

        final String imageUrl = coverImageUrl;
        executeAfterCommit(() -> notificationService.createNotification(
                new UserId(event.getUserId()),
                null,
                NotificationType.GAME_ADDED,
                "Game Added",
                event.getGameName() + " has been added to your library",
                event.getGameId(),
                imageUrl));
    }

    @EventListener
    public void handleAchievementAssigned(AchievementAssignedEvent event) {
        log.info("Handling AchievementAssignedEvent: {} unlocked for user {}",
                event.getAchievementName(),
                event.getUserId());

        // Look up the achievement icon
        String achievementIconUrl = null;
        try {
            GameDto game = gameApi.getGameById(new GameId(event.getGameId()));
            if (game != null) {
                achievementIconUrl = game.achievements().stream()
                        .filter(a -> a.id().equals(event.getAchievementId()))
                        .map(a -> a.iconUrl())
                        .findFirst()
                        .orElse(null);
            }
        } catch (Exception e) {
            log.warn("Failed to look up achievement icon for {}: {}", event.getAchievementId(), e.getMessage());
        }

        final String imageUrl = achievementIconUrl;
        // Store both gameId and achievementId for read-time icon lookup
        final String relatedEntityId = event.getGameId() + ":" + event.getAchievementId();
        executeAfterCommit(() -> notificationService.createNotification(
                new UserId(event.getUserId()),
                null,
                NotificationType.ACHIEVEMENT,
                "Achievement Unlocked",
                "You earned: " + event.getAchievementName() + " (+" + event.getRewardTokens() + " tokens)",
                relatedEntityId,
                imageUrl));
    }

    /**
     * Executes the given action after the current transaction commits.
     * If no transaction is active, executes immediately.
     */
    private void executeAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }
}
