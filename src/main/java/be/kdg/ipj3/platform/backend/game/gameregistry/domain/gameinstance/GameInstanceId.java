package be.kdg.ipj3.platform.backend.game.gameregistry.domain.gameinstance;

import java.util.UUID;

public record GameInstanceId(
        UUID value
) {
    public static GameInstanceId create() {
        return new GameInstanceId(UUID.randomUUID());
    }
}
