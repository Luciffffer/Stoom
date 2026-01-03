package be.kdg.ipj3.platform.backend.user.notification.domain;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record NotificationId(UUID id) {
    public NotificationId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("Notification with id " + id + " not found");
    }

    public static NotificationId fromString(String notificationId) {
        return new NotificationId(UUID.fromString(notificationId));
    }

    public static NotificationId create() {
        return new NotificationId(UUID.randomUUID());
    }
}
