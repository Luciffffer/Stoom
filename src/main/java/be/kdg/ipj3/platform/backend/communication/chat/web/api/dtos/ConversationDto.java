package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ChatType;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record ConversationDto(
        UUID id,
        List<UUID> participants,
        ChatType type,

        LocalDateTime created
) {
    public static ConversationDto from(Conversation conversation) {
        return new ConversationDto(
                conversation.getId().id(),
                conversation.getParticipants()
                        .stream()
                        .map(UserId::id)
                        .toList(),
                conversation.getType(),
                conversation.getCreated()
        );
    }

}
