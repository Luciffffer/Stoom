package be.kdg.ipj3.platform.backend.communication.chat.application.dtos;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ConversationDto(
        UUID id,
        List<ChatUserDto> participants,
        ConversationType type,
        LocalDateTime created,
        String gameId,
        String gameTitle,
        String gameCoverImageUrl
) {
}
