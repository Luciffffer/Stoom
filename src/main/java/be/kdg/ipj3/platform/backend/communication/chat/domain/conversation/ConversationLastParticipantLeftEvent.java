package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;

public class ConversationLastParticipantLeftEvent extends DomainEvent {
    private final ConversationId conversationId;

    public ConversationLastParticipantLeftEvent(ConversationId conversationId) {
        this.conversationId = conversationId;
    }

    public ConversationId getConversationId() {
        return conversationId;
    }
}
