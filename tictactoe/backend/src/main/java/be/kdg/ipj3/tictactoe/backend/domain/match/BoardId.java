package be.kdg.ipj3.tictactoe.backend.domain.match;

import org.springframework.util.Assert;

import java.util.UUID;

public record BoardId(UUID id) {
    public BoardId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static BoardId create() {
        return new BoardId(UUID.randomUUID());
    }
}