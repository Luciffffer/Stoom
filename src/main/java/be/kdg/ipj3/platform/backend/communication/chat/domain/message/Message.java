package be.kdg.ipj3.platform.backend.communication.chat.domain.message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

/**
 * Represents a message sent by a user in a conversation.
 * Aggregate because we dont want to fetch all messages when fetching a conversation.
 */
@AggregateRoot
public class Message {
    private final MessageId id;
    private final ConversationId conversationId;
    private final UserId senderId;
    private final String content;
    private final LocalDateTime sentAt;



    /**
     * Do not use directly in domain logic — use {@link #create(String, UserId, ConversationId)} instead.
     */
    public Message(MessageId id, ConversationId conversationId, UserId senderId, String content, LocalDateTime sentAt) {
        if (id == null) {
            throw new IllegalArgumentException("MessageId cannot be null.");
        }
        if (conversationId == null) {
            throw new IllegalArgumentException("ConversationId cannot be null.");
        }
        if (senderId == null) {
            throw new IllegalArgumentException("SenderId cannot be null.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (sentAt == null) {
            throw new IllegalArgumentException("sentAt timestamp cannot be null.");
        }

        this.id = id;
        this.conversationId = conversationId;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = sentAt;
    }

    /**
     * Creates a new message with the current timestamp.
     *
     * @param content         the text content of the message
     * @param senderId        the id of the user sending the message
     * @param conversationId  the id of the conversation the message belongs to
     */
    public static Message create(String content, UserId senderId, ConversationId conversationId) {
        return new Message(
                MessageId.create(),
                conversationId,
                senderId,
                content,
                LocalDateTime.now()
        );
    }

    public MessageId getId() {
        return id;
    }

    public ConversationId getConversationId() {
        return conversationId;
    }

    public UserId getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getSentAt() {
        return sentAt;
    }
}