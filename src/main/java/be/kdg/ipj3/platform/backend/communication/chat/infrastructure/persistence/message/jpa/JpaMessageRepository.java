package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.message.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaMessageRepository extends JpaRepository<JpaMessageEntity, UUID> {
    List<JpaMessageEntity> findByConversationId(UUID conversationId);


}
