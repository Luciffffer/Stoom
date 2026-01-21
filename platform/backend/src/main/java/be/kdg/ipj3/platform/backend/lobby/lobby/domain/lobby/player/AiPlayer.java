package be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record AiPlayer(
        PlayerId playerId,
        String aiTypeId
) {
    public AiPlayer {
        if (aiTypeId == null || aiTypeId.isBlank()) {
            throw new IllegalArgumentException("AI type ID must not be null or blank");
        }
    }
}
