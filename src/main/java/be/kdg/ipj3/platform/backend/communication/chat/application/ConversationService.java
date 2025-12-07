package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ChatType;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class ConversationService {
    private final ConversationRepository conversationRepository;

    public ConversationService(ConversationRepository conversationRepository) {
        this.conversationRepository = conversationRepository;
    }

    public Conversation getConversationById(UserId requesterId,ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if(!conversation.isParticipant(requesterId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }
        return conversation;
    }

    public List<Conversation> getConversationsOfUser(UserId userId) {
        return conversationRepository.findAllOfUser(userId);
    }


    public Conversation create(ChatType type, List<UserId> participantIds) {
        if (type == ChatType.DIRECT) {
            if (participantIds.size() != 2) {
                throw new IllegalArgumentException("Direct message conversations must have exactly 2 participants.");
            }
            UserId userA = participantIds.get(0);
            UserId userB = participantIds.get(1);
            return createDirectConversation(userA, userB);
        }
        throw new UnsupportedOperationException("Conversation type not supported: " + type);
    }

    private Conversation createDirectConversation(UserId userA, UserId userB) {
        // Check if conversation already exists
        Optional<Conversation> existing = conversationRepository.findDirectBetween(userA, userB);

        if (existing.isPresent()) {
            return existing.get(); // Return existing instead of creating a duplicate
        }

        Conversation conversation = Conversation.createDirectMessage(userA, userB);
        conversationRepository.save(conversation);
        return conversation;
    }
}
