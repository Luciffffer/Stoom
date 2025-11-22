package be.kdg.ipj3.tictactoe.backend.domain.match;

import org.springframework.util.Assert;

import java.util.UUID;

public record MatchId(UUID id) {
    public MatchId {
        Assert.notNull(id, "Id cannot be null");
    }

    public static MatchId create() {
        return new MatchId(UUID.randomUUID());
    }
}