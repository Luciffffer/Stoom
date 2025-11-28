package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Category(
        String name
) {
    public Category {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be null or blank");
        }

        name = name.toLowerCase().trim();

        if (name.length() < 3 || name.length() > 35) {
            throw new IllegalArgumentException("Category name cannot be less than 3 or more than 35 characters");
        }
    }
}
