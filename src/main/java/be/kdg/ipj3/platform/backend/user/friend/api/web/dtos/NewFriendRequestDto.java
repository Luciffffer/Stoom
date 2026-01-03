package be.kdg.ipj3.platform.backend.user.friend.api.web.dtos;

import java.util.UUID;

public record NewFriendRequestDto(
        UUID receiverId
) {}
