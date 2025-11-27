package be.kdg.ipj3.platform.backend.game.gameregistry.domain.game;

import org.jmolecules.ddd.annotation.ValueObject;

@ValueObject
public record Category(
        String name
) {
    public static Category fromName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Category name cannot be null or blank");
        }
        return new Category(name);
    }
}
