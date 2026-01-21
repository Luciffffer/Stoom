package be.kdg.ipj3.anticorruptionlayer.domain.gameregistration;

import org.jmolecules.ddd.annotation.Entity;
import org.jmolecules.ddd.annotation.Identity;

@Entity
public class Achievement {

    @Identity
    private final AchievementId id;
    private final String name;
    private final String description;
    private final String iconPath;

    public Achievement(
            final AchievementId id,
            final String name,
            final String description,
            final String iconPath
    ) {
        this.description = description;
        this.id = id;
        this.name = name;
        this.iconPath = iconPath;
    }

    public String getDescription() {
        return description;
    }

    public String getIconPath() {
        return iconPath;
    }

    public AchievementId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "Achievement{" +
                "description='" + description + '\'' +
                ", id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", iconPath='" + iconPath + '\'' +
                '}';
    }
}
