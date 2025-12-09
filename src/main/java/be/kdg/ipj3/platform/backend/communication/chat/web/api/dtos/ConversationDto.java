package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ConversationDto(
        UUID id,
        List<ChatUserDto> participants,
        ConversationType type,
        LocalDateTime created
) {
}
