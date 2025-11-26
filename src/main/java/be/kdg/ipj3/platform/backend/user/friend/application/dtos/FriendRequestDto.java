package be.kdg.ipj3.platform.backend.user.friend.application.dtos;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequest;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record FriendRequestDto(
        UUID requestId,
        UUID senderId,
        String senderUsername,
        LocalDateTime sentAt,
        FriendRequestStatus status
) {
    public static FriendRequestDto from(FriendRequest request, User sender) {
        return new FriendRequestDto(
                request.getId().id(),
                sender.getUserId().id(),
                sender.getUsername(),
                request.getSentAt(),
                request.getStatus()
        );
    }
}
