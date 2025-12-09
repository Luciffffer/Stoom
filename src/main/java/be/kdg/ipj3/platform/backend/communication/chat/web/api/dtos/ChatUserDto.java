package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import be.kdg.ipj3.platform.backend.user.profile.domain.Profile;
import be.kdg.ipj3.platform.backend.user.profile.domain.User;

import java.util.UUID;

public record ChatUserDto(
        UUID id,
        String username,
        String avatarUrl
) {}
