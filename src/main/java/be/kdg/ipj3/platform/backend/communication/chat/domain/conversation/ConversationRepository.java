package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import java.util.Optional;

public interface ConversationRepository {
    void save(Conversation conversation);
    Optional<Conversation> findById(ConversationId id);

}
