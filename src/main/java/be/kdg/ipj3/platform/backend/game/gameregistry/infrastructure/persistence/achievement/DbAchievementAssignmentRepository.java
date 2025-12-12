package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa.JpaAchievementAssignmentEntity;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa.JpaAchievementAssignmentRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DbAchievementAssignmentRepository implements AchievementAssignmentRepository {

    private final JpaAchievementAssignmentRepository jpaAchievementAssignmentRepository;

    public DbAchievementAssignmentRepository(JpaAchievementAssignmentRepository jpaAchievementAssignmentRepository) {
        this.jpaAchievementAssignmentRepository = jpaAchievementAssignmentRepository;
    }

    @Override
    public void save(AchievementAssignment achievementAssignment) {
        JpaAchievementAssignmentEntity jpaAchievementAssignmentEntity = JpaAchievementAssignmentEntity.fromDomain(achievementAssignment);
        this.jpaAchievementAssignmentRepository.save(jpaAchievementAssignmentEntity);
    }

    @Override
    public Optional<AchievementAssignment> findByAchievementIdAndGameIdAndUserId(
            AchievementId achievementId,
            GameId gameId,
            UserId userId
    ) {
        return this.jpaAchievementAssignmentRepository
                .findById_AchievementIdAndId_GameIdAndId_UserId(achievementId.value(), gameId.value(), userId.id())
                .map(JpaAchievementAssignmentEntity::toDomain);
    }

    @Override
    public List<AchievementAssignment> findByUserId(UserId userId) {
        return this.jpaAchievementAssignmentRepository
                .findById_UserId(userId.id())
                .stream()
                .map(JpaAchievementAssignmentEntity::toDomain)
                .toList();
    }

    @Override
    public void deleteByUserId(UserId userId) {
        this.jpaAchievementAssignmentRepository.deleteById_UserId(userId.id());
    }
}
