package be.kdg.ipj3.platform.backend.user.friend.api.web.dtos;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest.FriendRequestStatus;

public record UpdateFriendRequestStatusDto(
        FriendRequestStatus status
) { }
