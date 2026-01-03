package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;

import java.time.LocalDateTime;
import java.util.UUID;

public record MessageDto(
        UUID id,
        UUID conversationId,
        String senderId,
        String content,
        LocalDateTime sentAt
) {
    public static MessageDto from(Message message) {
        return new MessageDto(
                message.getId().id(),
                message.getConversationId().id(),
                message.getSenderId().id().toString(),
                message.getContent(),
                message.getSentAt()
        );
    }

    public static MessageDto from(UUID id, UUID conversationId, String senderId, String content, LocalDateTime sentAt) {
        return new MessageDto(
                id,
                conversationId,
                senderId,
                content,
                sentAt
        );
    }
}
