package be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa.JpaAchievementAssignmentEntity;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.persistence.achievement.jpa.JpaAchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.FriendshipRepository;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipEntity;
import be.kdg.ipj3.platform.backend.user.friend.infrastructure.persistence.friendship.jpa.JpaFriendshipRepository;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;
import org.springframework.stereotype.Repository;

import java.util.List;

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


}
