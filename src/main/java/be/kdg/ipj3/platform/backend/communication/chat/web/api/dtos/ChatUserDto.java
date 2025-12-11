package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import java.util.UUID;

public record ChatUserDto(
        UUID id,
        String username,
        String avatarUrl
) {}
