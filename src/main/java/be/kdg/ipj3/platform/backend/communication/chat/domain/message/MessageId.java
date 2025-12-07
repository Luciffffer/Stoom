package be.kdg.ipj3.platform.backend.communication.chat.domain.message;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record MessageId(UUID id) {
    public MessageId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Message with id " + id + " not found");
    }

    public static MessageId fromString(String userId) {
        return new MessageId(UUID.fromString(userId));
    }

    public static MessageId create() {
        return new MessageId(UUID.randomUUID());
    }
}
