package be.kdg.ipj3.platform.backend.communication.chat.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.communication.chat.application.events.AiChatMessageCreatedEvent;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.Conversation;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationRepository;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;
import jakarta.transaction.Transactional;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Transactional
@Service
public class MessageService {
    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final ApplicationEventPublisher eventPublisher;

    public MessageService(MessageRepository messageRepository, ConversationRepository conversationRepository, ApplicationEventPublisher eventPublisher) {
        this.messageRepository = messageRepository;
        this.conversationRepository = conversationRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * Returns the latest N messages in ascending order (oldest -> newest) for frontend.
     */
    public List<Message> getMessagesAsc(
            UserId requesterId,
            ConversationId conversationId,
            int limit,
            Optional<MessageId> beforeMessageId
    ) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if (!conversation.isParticipant(requesterId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }

        List<Message> messages;

        if (beforeMessageId.isPresent()) {
            // Find the message corresponding to the cursor
            Message cursorMessage = messageRepository.findById(beforeMessageId.get())
                    .orElseThrow(() -> new IllegalArgumentException("Cursor message not found"));

            // Fetch messages before the cursor by sentAt
            messages = messageRepository.findMessagesBeforeDesc(conversationId, cursorMessage, limit);
        } else {
            // Fetch latest messages
            messages = messageRepository.findLatestMessagesDesc(conversationId, limit);
        }

        // Reverse to ASC (oldest -> newest) for frontend
        // In memory because getting last N in ASC order would be inefficient in the database
        // limit has maximum value to avoid performance issues
        // Make mutable before reversing
        return new ArrayList<>(messages) {{
            Collections.reverse(this);
        }};
    }

    public boolean existsOlderMessage(ConversationId conversationId, MessageId oldestMessageId) {
        return messageRepository.existsOlderMessage(conversationId, oldestMessageId);
    }

    public Message addMessageToConversation(String content, UserId authenticatedUserId, ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);

        if(!conversation.isParticipant(authenticatedUserId)) {
            throw new ForbiddenException("User is not allowed to access this conversation.");
        }

        Message message = Message.create(content, authenticatedUserId, conversationId);

        if(conversation.getType() == ConversationType.AIBOT) {
            // Send out application event
            eventPublisher.publishEvent(new AiChatMessageCreatedEvent(message));
        }
        else{
            // Only save message for non-AI bot conversations,
            messageRepository.save(message);
        }

        return  message;
    }

    public Message addLeftMessageToConversation(UserId userId, ConversationId conversationId) {
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(conversationId::notFound);


        Message message = Message.create("Left the conversation", userId, conversationId);

        // Save message
        messageRepository.save(message);

        return  message;
    }
}
