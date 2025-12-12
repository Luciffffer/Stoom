package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "achievements_assignments")
public class JpaAchievementAssignmentEntity {

    @EmbeddedId
    private JpaAchievementAssignmentEntityId id;

    @Column(nullable = false)
    private LocalDateTime unlockedAt;

    protected JpaAchievementAssignmentEntity() { } // For JPA

    public JpaAchievementAssignmentEntity(
            String achievementId,
            String gameId,
            UUID userId,
            LocalDateTime unlockedAt
    ) {
        this.id = new JpaAchievementAssignmentEntityId(achievementId, gameId, userId);
        this.unlockedAt = unlockedAt;
    }

    public static JpaAchievementAssignmentEntity fromDomain(AchievementAssignment aa) {
        return new JpaAchievementAssignmentEntity(
                aa.getAchievementId().value(),
                aa.getGameId().value(),
                aa.getUserId().id(),
                aa.getUnlockedAt()
        );
    }

    public AchievementAssignment toDomain() {
        return new AchievementAssignment(
                new AchievementId(this.id.getAchievementId()),
                new GameId(this.id.getGameId()),
                new UserId(this.id.getUserId()),
                this.unlockedAt
        );
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        JpaAchievementAssignmentEntity that = (JpaAchievementAssignmentEntity) o;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}
