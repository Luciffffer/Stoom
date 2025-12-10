package be.kdg.ipj3.platform.backend.communication.chat.domain.message;

import be.kdg.ipj3.platform.backend.communication.chat.domain.conversation.ConversationId;
import java.util.List;
import java.util.Optional;

public interface MessageRepository {

    void save(Message message);
    List<Message> findByConversationId(ConversationId conversationId);
    Optional<Message> findById(MessageId id);
    List<Message> findLatestMessagesDesc(ConversationId conversationId, int limit);
    List<Message> findMessagesBeforeDesc(ConversationId conversationId, Message beforeMessage, int limit);

    boolean existsOlderMessage(ConversationId conversationId, MessageId oldestMessageId);

}
