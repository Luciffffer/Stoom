package be.kdg.ipj3.platform.backend.user.friend.domain.friendrequest;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record FriendRequestId(UUID id) {
    public FriendRequestId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static FriendRequestId fromString(String userId) {
        return new FriendRequestId(UUID.fromString(userId));
    }

    public static FriendRequestId create() {
        return new FriendRequestId(UUID.randomUUID());
    }
}
