package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record AiPlayer(
        PlayerId playerId,
        AiDifficulty difficulty
) {
    public AiPlayer {
        if (difficulty == null) {
            throw new IllegalArgumentException("AI difficulty must not be null");
        }
    }

    public enum AiDifficulty {
        EASY,
        MEDIUM,
        HARD
    }
}
