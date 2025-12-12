package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaAchievementAssignmentRepository extends JpaRepository<JpaAchievementAssignmentEntity, JpaAchievementAssignmentEntityId> {
    Optional<JpaAchievementAssignmentEntity> findById_AchievementIdAndId_GameIdAndId_UserId(
            String achievementId,
            String gameId,
            UUID userId
    );

    List<JpaAchievementAssignmentEntity> findById_UserId(UUID userId);

    void deleteById_UserId(UUID userId);
}
