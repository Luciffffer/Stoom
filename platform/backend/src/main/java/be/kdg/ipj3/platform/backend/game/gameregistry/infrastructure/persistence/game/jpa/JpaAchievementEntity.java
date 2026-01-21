package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import jakarta.persistence.*;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {

    @EmbeddedId
    private JpaAchievementEntityId id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Column(nullable = false)
    private String iconPath;

    @ManyToOne
    @MapsId("gameId")
    private JpaGameEntity game;

    protected JpaAchievementEntity() { } // For JPA

    public JpaAchievementEntity(
            final String achievementId,
            final String name,
            final String description,
            final String iconPath
    ) {
        this.id = new JpaAchievementEntityId(achievementId);
        this.name = name;
        this.description = description;
        this.iconPath = iconPath;
    }

    // Setters

    public void setGame(JpaGameEntity game) {
        this.game = game;
        this.id.setGameId(game.getId());
    }

    // Mapping methods

    public static JpaAchievementEntity fromDomain(Achievement achievement) {
        return new JpaAchievementEntity(
                achievement.id().value(),
                achievement.name(),
                achievement.description(),
                achievement.iconPath()
        );
    }

    public Achievement toDomain() {
        return new Achievement(
                new AchievementId(this.id.getAchievementId()),
                this.name,
                this.description,
                this.iconPath
        );
    }


}
