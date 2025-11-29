package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaAchievementEntityId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "achievements")
public class JpaAchievementAssignmentEntity {

    @EmbeddedId
    private JpaAchievementAssignmentEntityId id;

    @Column(nullable = false)
    private LocalDateTime unlockedAt;

    protected JpaAchievementAssignmentEntity() { } // For JPA

    public JpaAchievementAssignmentEntity(String achievementId, String gameId, LocalDateTime unlockedAt) {
        this.id = new JpaAchievementAssignmentEntityId(achievementId, gameId);
        this.unlockedAt = unlockedAt;
    }


    public static JpaAchievementAssignmentEntity fromDomain(AchievementAssignment achievementAssignment) {
        return new JpaAchievementAssignmentEntity(
                achievementAssignment.getAchievementId().value(),
                achievementAssignment.getGameId().value(),
                achievementAssignment.getUnlockedAt()
        );
    }

    public AchievementAssignment toDomain() {
        return new AchievementAssignment(
                new AchievementId(this.id.getAchievementId()),
                new GameId(this.id.getGameId()),
                this.unlockedAt
        );
    }
}
