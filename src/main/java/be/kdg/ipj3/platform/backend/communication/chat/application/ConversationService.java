package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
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


    /*
     * For DIRECT conversations, exactly 2 participants are required.
     * For GROUP conversations, at least 2 participants are required. OPTIONAL gameId can be provided.
     * For AIBOT conversations, exactly 1 participant is required.
     */
    public Conversation create(ConversationType type, List<UserId> participantIds, GameId gameId) {
        if (type == ConversationType.DIRECT) {
            if (participantIds.size() != 2) {
                throw new IllegalArgumentException("Direct message conversations must have exactly 2 participants.");
            }
            UserId userA = participantIds.get(0);
            UserId userB = participantIds.get(1);
            return createDirectConversation(userA, userB);
        }
        if(type == ConversationType.GROUP) {
            if( participantIds.size() < 2) {
                throw new IllegalArgumentException("Group chat conversations must have at least 2 participants.");
            }
            return createGroupConversation(participantIds, gameId);
        }
        if(type == ConversationType.AIBOT){
            if(participantIds.size() != 1) {
                throw new IllegalArgumentException("AI bot conversations must have exactly 1 participant.");
            }
            return createAIBotConversation(participantIds.get(0));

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

    private Conversation createGroupConversation(List<UserId> participantIds, GameId gameId) {
        Conversation conversation = Conversation.createGroupChat(participantIds, gameId);
        conversationRepository.save(conversation);
        return conversation;
    }

    private Conversation createAIBotConversation(UserId userId) {
        // Check if AI bot conversation already exists
        Optional<Conversation> existing = conversationRepository.findAiBotFor(userId);

        if (existing.isPresent()) {
            return existing.get(); // Return existing instead of creating a duplicate
        }

        Conversation conversation = Conversation.createAIBotConversation(userId);
        conversationRepository.save(conversation);
        return conversation;
    }
}
