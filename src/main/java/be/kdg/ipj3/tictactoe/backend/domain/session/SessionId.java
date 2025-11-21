package be.kdg.ipj3.tictactoe.backend.domain.session;

import org.springframework.util.Assert;

import java.util.UUID;

public record SessionId(UUID id) {
    public SessionId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static SessionId create() {
        return new SessionId(UUID.randomUUID());
    }
}