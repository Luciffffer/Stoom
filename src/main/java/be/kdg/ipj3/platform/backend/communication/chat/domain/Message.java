package be.kdg.ipj3.platform.backend.communication.chat.domain;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import org.jmolecules.ddd.annotation.Entity;

import java.time.LocalDateTime;

@Entity
public class Message {
    private final MessageId id;
    private final UserId senderId;
    private final String content;
    private final LocalDateTime sentAt;

    /**
     * Do not use directly in domain logic — use {@link #create(String, UserId)} instead.
     * Creates a new Message. This constructor also checks that the content
     * and sender information are valid.
     */
    public Message(MessageId id, UserId senderId, String content, LocalDateTime sentAt) {
        if (senderId == null) {
            throw new IllegalArgumentException("SenderId cannot be null.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be empty.");
        }
        if (id == null) {
            throw new IllegalArgumentException("MessageId cannot be null.");
        }
        if (sentAt == null) {
            throw new IllegalArgumentException("sentAt timestamp cannot be null.");
        }

        this.id = id;
        this.senderId = senderId;
        this.content = content;
        this.sentAt = sentAt;
    }

    /**
     * Creates a new message with the current timestamp.
     *
     * @param content  the text content of the message
     * @param senderId the id of the user who sends the message
     * @return a new Message instance
     * @throws IllegalArgumentException if content is empty or senderId is null
     */
    public static Message create(String content, UserId senderId) {
        return new Message(
                MessageId.create(),
                senderId,
                content,
                LocalDateTime.now()
        );
    }
}