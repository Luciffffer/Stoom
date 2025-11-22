package be.kdg.ipj3.tictactoe.backend.domain;

import org.springframework.util.Assert;

import java.util.UUID;

public record UserId(UUID id) {
    public UserId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static UserId create() {
        return new UserId(UUID.randomUUID());
    }
}