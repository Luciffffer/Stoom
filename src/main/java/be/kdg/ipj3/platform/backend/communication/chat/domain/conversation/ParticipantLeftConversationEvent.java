package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

public class ParticipantLeftConversationEvent extends DomainEvent {
    private final ConversationId conversationId;
    private final UserId participantId;

    public ParticipantLeftConversationEvent(ConversationId conversationId, UserId participantId) {
        this.conversationId = conversationId;
        this.participantId = participantId;
    }

    public ConversationId getConversationId() {
        return conversationId;
    }

    public UserId getParticipantId() {
        return participantId;
    }
}
