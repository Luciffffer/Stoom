package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import java.util.List;
import java.util.UUID;

public record MessagesResponseDto(
        List<MessageDto> messages,
        boolean hasMore,
        UUID nextCursor
) {}
