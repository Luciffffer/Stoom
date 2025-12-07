package be.kdg.ipj3.chess.backend.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.chess.backend.domain.achievement.Achievement;
import be.kdg.ipj3.chess.backend.domain.achievement.AchievementId;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.net.URI;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(name = "icon_path", nullable = true)
    private String iconPath;

    protected JpaAchievementEntity() { } // For JPA

    public JpaAchievementEntity(
            final String id,
            final String name,
            final String description,
            final String iconPath
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconPath = iconPath;
    }

    // Mapping methods

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.getId().value(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconPath()
        );
    }

    public Achievement toDomain() {
        return new Achievement(
                new AchievementId(this.id),
                this.name,
                this.description,
                this.iconPath
        );
    }

}
