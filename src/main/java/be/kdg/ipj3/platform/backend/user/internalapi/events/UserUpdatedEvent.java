package be.kdg.ipj3.platform.backend.user.internalapi.events;

import be.kdg.ipj3.platform.backend.common.domain.DomainEvent;

import java.util.UUID;

// This event is in our internal API because
// other bounded contexts might be interested in user creation events.

public class UserUpdatedEvent extends DomainEvent {

    private final UUID userId;
    private final String username;
    private final String avatarUrl;

    public UserUpdatedEvent(
            final UUID userId,
            final String username,
            final String avatarUrl
    ) {
        super();
        this.userId = userId;
        this.username = username;
        this.avatarUrl = avatarUrl;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getAvatarUrl() {
        return avatarUrl;
    }
}