package be.kdg.ipj3.anticorruptionlayer.domain.game;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public record Achievement(
        @Identity
        String code,
        String name,
        String description,
        String iconUrl
) {
}
