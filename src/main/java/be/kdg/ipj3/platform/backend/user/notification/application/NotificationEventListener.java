package be.kdg.ipj3.platform.backend.user.notification.application;

import be.kdg.ipj3.platform.backend.lobby.FriendInvitedToLobbyEvent;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.events.FriendRequestSentEvent;
import be.kdg.ipj3.platform.backend.user.notification.domain.NotificationType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Service
@Transactional
public class NotificationEventListener {

    private static final Logger log = LogManager.getLogger(NotificationEventListener.class);
    private final NotificationService notificationService;

    public NotificationEventListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleFriendInvitedToLobby(FriendInvitedToLobbyEvent event) {
        log.info("Handling FriendInvitedToLobbyEvent: {} invited {} to lobby {}",
                event.getInviterUsername(),
                event.getInvitedUserId(),
                event.getLobbyId().id());

        notificationService.createNotification(
                new UserId(event.getInvitedUserId()),
                NotificationType.LOBBY_INVITE,
                "Lobby Invite",
                event.getInviterUsername() + " has invited you to join their lobby",
                event.getInviteCode());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleFriendRequestSent(FriendRequestSentEvent event) {
        log.info("Handling FriendRequestSentEvent: {} sent friend request to {}",
                event.getSenderUsername(),
                event.getReceiverId());

        notificationService.createNotification(
                new UserId(event.getReceiverId()),
                NotificationType.FRIEND_REQUEST,
                "Friend Request",
                event.getSenderUsername() + " sent you a friend request",
                event.getFriendRequestId().toString());
    }
}
