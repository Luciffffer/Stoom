package be.kdg.ipj3.platform.backend.communication.chat.domain.message;
import be.kdg.ipj3.platform.backend.communication.api.ConversationId;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.jmolecules.ddd.annotation.AggregateRoot;

import java.time.LocalDateTime;

/**
 * Represents a message sent by a user in a conversation.
 * Aggregate because we dont want to fetch all messages when fetching a conversation.
 */
@AggregateRoot
public record Message(MessageId id, ConversationId conversationId, UserId senderId, String content,
                      LocalDateTime sentAt) {
    /**
     * Do not use directly in domain logic — use {@link #create(String, UserId, ConversationId)} instead.
     */
    public Message {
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

    }

    /**
     * Creates a new message with the current timestamp.
     *
     * @param content        the text content of the message
     * @param senderId       the id of the user sending the message
     * @param conversationId the id of the conversation the message belongs to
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
}