package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Transactional
@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;

    public MessageService(MessageRepository messageRepository, ConversationRepository conversationRepository) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
    }

    public List<Message> getAllMessagesOfConversation(UserId requesterId, ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if(!conversation.isParticipant(requesterId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }

        return messageRepository.findByConversationId(conversationId);
    }

    public Message addMessageToConversation(String content, UserId authenticatedUserId, ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if(!conversation.isParticipant(authenticatedUserId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }

        Message message = Message.create(content, authenticatedUserId, conversationId);
        messageRepository.save(message);
        return  message;
    }
}
