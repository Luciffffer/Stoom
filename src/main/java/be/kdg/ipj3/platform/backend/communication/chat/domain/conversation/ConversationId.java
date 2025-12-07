package be.kdg.ipj3.platform.backend.communication.chat.domain.conversation;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record ConversationId(UUID id) {
    public ConversationId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Conversation with id " + id + " not found");
    }

    public static ConversationId fromString(String userId) {
        return new ConversationId(UUID.fromString(userId));
    }

    public static ConversationId create() {
        return new ConversationId(UUID.randomUUID());
    }
}
