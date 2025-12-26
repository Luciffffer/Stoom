package be.kdg.ipj3.anticorruptionlayer.domain.game;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public record AiBot(
        @Identity
        String id,
        String difficultyLevel,
        String iconUrl,
        int order
) {
}
