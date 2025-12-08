package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(
        UUID id,
        UUID conversationId,
        UUID senderId,
        String content,
        LocalDateTime sentAt
) {
    public static MessageDto from(Message message) {
        return new MessageDto(
                message.getId().id(),
                message.getConversationId().id(),
                message.getSenderId().id(),
                message.getContent(),
                message.getSentAt()
        );
    }
}
