package be.kdg.ipj3.platform.backend.user.friend.domain.friendship;

import be.kdg.ipj3.platform.backend.user.profile.domain.exception.NotFoundException;
import org.jmolecules.ddd.annotation.ValueObject;
import org.springframework.util.Assert;

import java.util.UUID;

@ValueObject
public record FriendshipId(UUID id) {
    public FriendshipId {
        Assert.notNull(id, "id must not be null");
    }

    public NotFoundException notFound() {
        return new NotFoundException("User with id " + id + " not found");
    }

    public static FriendshipId fromString(String userId) {
        return new FriendshipId(UUID.fromString(userId));
    }

    public static FriendshipId create() {
        return new FriendshipId(UUID.randomUUID());
    }
}
