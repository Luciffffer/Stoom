package be.kdg.ipj3.platform.backend.communication.chat.web.api.dtos;


import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;

import java.util.List;
import java.util.UUID;

public record NewConversationDto(
        ConversationType type, List<UUID> participantIds
) {}
