package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageRepository;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message.jpa.JpaMessageEntity;
import be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message.jpa.JpaMessageRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class DbMessageRepository implements MessageRepository {

    private final JpaMessageRepository jpaMessageRepository;

    public DbMessageRepository(JpaMessageRepository jpaMessageRepository) {
        this.jpaMessageRepository = jpaMessageRepository;
    }

    @Override
    public void save(Message message) {
        JpaMessageEntity entity = JpaMessageEntity.fromDomain(message);
        jpaMessageRepository.save(entity);
    }

    @Override
    public List<Message> findByConversationId(ConversationId id) {
        return jpaMessageRepository.findByConversationId(id.id())
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public Optional<Message> findById(MessageId id) {
        return jpaMessageRepository.findById(id.id())
                .map(JpaMessageEntity::toDomain);
    }

    @Override
    public List<Message> findLatestMessagesDesc(ConversationId conversationId, int limit) {
        Pageable pageable = PageRequest.of(0, limit);

        return jpaMessageRepository
                .findLatestMessagesDesc(conversationId.id(), pageable)
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public List<Message> findMessagesBeforeDesc(
            ConversationId conversationId,
            Message beforeMessage,
            int limit
    ) {
        Pageable pageable = PageRequest.of(0, limit);

        return jpaMessageRepository
                .findMessagesBeforeDesc(
                        conversationId.id(),
                        beforeMessage.getSentAt(),
                        pageable
                )
                .stream()
                .map(JpaMessageEntity::toDomain)
                .toList();
    }

    @Override
    public boolean existsOlderMessage(ConversationId conversationId, MessageId oldestMessageId) {
        List<UUID> result = jpaMessageRepository.findOneOlderMessage(
                conversationId.id(),
                findById(oldestMessageId).orElseThrow().getSentAt(), // get sentAt of oldest message
                PageRequest.of(0, 1)
        );
        return !result.isEmpty();
    }

}
