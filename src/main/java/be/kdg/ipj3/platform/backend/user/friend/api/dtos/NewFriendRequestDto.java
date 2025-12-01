package be.kdg.ipj3.platform.backend.user.friend.api.dtos;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.time.LocalDateTime;
import java.util.UUID;

public record NewFriendRequestDto(
        UUID receiverId
) {}
