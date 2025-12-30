package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository {
    void save(Conversation conversation);
    Optional<Conversation> findById(ConversationId id);
    List<Conversation> findAllOfUser(UserId userId);
    Optional<Conversation> findDirectBetween(UserId userA, UserId userB);
    Optional<Conversation> findAiBotFor(UserId userId);
    void delete(Conversation conversation);

}
