package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message.jpa;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "messages")
public class JpaMessageEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID conversationId;

    @Column(nullable = false)
    private UUID senderUserId;

    @Column(nullable = false)
    private String content;

    @Column(nullable = false)
    private LocalDateTime sentAt;

    protected JpaMessageEntity() {} // Required by JPA

    public JpaMessageEntity(UUID id, UUID conversationId, UUID senderUserId, String content, LocalDateTime sentAt) {
        this.content = content;
        this.conversationId = conversationId;
        this.id = id;
        this.senderUserId = senderUserId;
        this.sentAt = sentAt;
    }

    public Message toDomain() {
        return new Message(new MessageId(id), new ConversationId(conversationId), new UserId(senderUserId), content, sentAt);
    }

    public static JpaMessageEntity fromDomain(Message message) {
        return new JpaMessageEntity(
                message.getId().id(),
                message.getConversationId().id(),
                message.getSenderId().id(),
                message.getContent(),
                message.getSentAt()
        );
    }
}