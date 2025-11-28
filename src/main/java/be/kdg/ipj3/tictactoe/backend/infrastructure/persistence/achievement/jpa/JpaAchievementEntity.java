package be.kdg.ipj3.tictactoe.backend.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.achievement.Achievement;
import be.kdg.ipj3.tictactoe.backend.domain.match.Symbol;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "achievements")
public class JpaAchievementEntity {

    // De ID van de achievement (e.g., "first-game"), gebruikt als primaire sleutel
    @Id
    private String id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = true)
    private String iconUrl;

    protected JpaAchievementEntity() {}

    public JpaAchievementEntity(String id, String name, String description, String iconUrl) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.iconUrl = iconUrl;
    }

    public static JpaAchievementEntity fromDomain(Achievement achievement){
        return new JpaAchievementEntity(
                achievement.getId(),
                achievement.getName(),
                achievement.getDescription(),
                achievement.getIconUrl()
        );
    }

    public static Achievement toDomain(JpaAchievementEntity entity){
        return new Achievement(
                entity.id,          // id is de 2e parameter
                entity.name,        // name is de 3e parameter
                entity.description, // description is de 1e parameter in Domain constructor
                entity.iconUrl      // iconUrl is de 4e parameter
        );
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getIconUrl() { return iconUrl; }
}