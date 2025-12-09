package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message.jpa;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.Message;
import be.kdg.ipj3.platform.backend.communication.chat.domain.message.MessageId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    List<JpaMessageEntity> findByConversationId(UUID conversationId);
    @Query("""
       SELECT m FROM JpaMessageEntity m
       WHERE m.conversationId = :conversationId
       ORDER BY m.sentAt DESC
       """)
    List<JpaMessageEntity> findLatestMessagesDesc(UUID conversationId, Pageable pageable);

    @Query("""
   SELECT m FROM JpaMessageEntity m
   WHERE m.conversationId = :conversationId
     AND m.sentAt < :beforeSentAt
   ORDER BY m.sentAt DESC
   """)
    List<JpaMessageEntity> findMessagesBeforeDesc(
            UUID conversationId,
            LocalDateTime beforeSentAt,
            Pageable pageable
    );

    @Query("""
       SELECT m.id FROM JpaMessageEntity m
       WHERE m.conversationId = :conversationId
         AND m.sentAt < :oldestSentAt
    """)
    List<UUID> findOneOlderMessage(
            UUID conversationId,
           LocalDateTime oldestSentAt,
            Pageable pageable
    );




}
