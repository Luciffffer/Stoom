package be.kdg.ipj3.platform.backend.communication.chat.infrastructure.persistence.conversation.jpa;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.UUID;

public interface JpaConversationRepository extends JpaRepository<JpaConversationEntity, UUID> {

}
