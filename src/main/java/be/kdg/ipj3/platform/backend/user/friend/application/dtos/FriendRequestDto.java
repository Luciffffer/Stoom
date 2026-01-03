package be.kdg.ipj3.platform.backend.user.friend.application.dtos;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;


public record FriendRequestDto(
        UUID requestId,

        // Full Identity Data
        UUID senderId,
        String senderUsername,
        String senderAvatarUrl,
        String senderAvatarFrameUrl,

        UUID receiverId,
        String receiverUsername,
        String receiverAvatarUrl,
        String receiverAvatarFrameUrl,

        // Request Details
        LocalDateTime sentAt,
        FriendRequestStatus status
) {
    /**
     * Creates a DTO using the complete details of the sender and the receiver.
     * @param request The domain FriendRequest entity.
     * @param sender The User object representing the sender.
     * @param receiver The User object representing the receiver.
     */
    public static FriendRequestDto from(FriendRequest request, User sender, User receiver, String senderAvatarUrl, String receiverAvatarUrl, String senderAvatarFrameUrl, String receiverAvatarFrameUrl) {
        return new FriendRequestDto(
                request.getId().id(),
                sender.getUserId().id(),
                sender.getUsername().username(),
                senderAvatarUrl,
                senderAvatarFrameUrl,
                receiver.getUserId().id(),
                receiver.getUsername().username(),
                receiverAvatarUrl,
                receiverAvatarFrameUrl,
                request.getSentAt(),
                request.getStatus()
        );
    }
}

