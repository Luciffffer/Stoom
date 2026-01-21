package be.kdg.ipj3.platform.backend.game.order.domain;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record OrderId(UUID id) {
    public OrderId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static OrderId fromString(String userId) {
        return new OrderId(UUID.fromString(userId));
    }

    public static OrderId create() {
        return new OrderId(UUID.randomUUID());
    }
}
