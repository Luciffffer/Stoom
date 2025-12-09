package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.aibot;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record AiBotId(String value) {
    public AiBotId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("AI Bot ID cannot be null or blank");
        }
    }
}
