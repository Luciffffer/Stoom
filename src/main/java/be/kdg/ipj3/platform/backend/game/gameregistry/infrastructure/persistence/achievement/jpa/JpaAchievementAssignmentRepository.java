package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.game.jpa.JpaGameEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaAchievementAssignmentRepository extends JpaRepository<JpaAchievementAssignmentEntity, JpaAchievementAssignmentEntityId> {
    Optional<JpaAchievementAssignmentEntity> findById_AchievementIdAndId_GameIdAndUserId(
            String achievementId,
            String gameId,
            UUID userId
    );

    List<JpaAchievementAssignmentEntity> findByUserId(UUID userId);
}
