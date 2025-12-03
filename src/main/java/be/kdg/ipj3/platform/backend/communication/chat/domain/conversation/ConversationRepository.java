package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.communication.common.domain.UserId;

import java.util.Optional;

public interface ConversationRepository {
    void save(Conversation conversation);
    Optional<Conversation> findById(ConversationId id);
    Optional<Conversation> findDirectBetween(UserId userA, UserId userB);

}
