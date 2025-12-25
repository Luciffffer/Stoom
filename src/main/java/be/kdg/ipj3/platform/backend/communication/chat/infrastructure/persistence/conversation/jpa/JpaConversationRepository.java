package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationType;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaConversationRepository extends JpaRepository<JpaConversationEntity, UUID> {

    @Query("""
        SELECT c FROM JpaConversationEntity c
        WHERE c.type = 'DIRECT'
          AND :userA IN (SELECT p FROM c.participantUserIds p)
          AND :userB IN (SELECT p FROM c.participantUserIds p)
    """)
    Optional<JpaConversationEntity> findDirectConversationBetween(UUID userA, UUID userB);

    List<JpaConversationEntity> findAllByParticipantUserIdsContainsAndTypeNot(UUID id, ConversationType type, Sort sort );

    @Query("""
        SELECT c FROM JpaConversationEntity c
        WHERE c.type = 'AIBOT'
          AND :userId IN (SELECT p FROM c.participantUserIds p)
    """)
    Optional<JpaConversationEntity> findAiBotConversationFor(UUID userId);
}
