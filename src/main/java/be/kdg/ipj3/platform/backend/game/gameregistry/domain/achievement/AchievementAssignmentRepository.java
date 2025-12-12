package be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;

import java.util.List;
import java.util.Optional;

public interface AchievementAssignmentRepository {
    void save(AchievementAssignment achievementAssignment);

    Optional<AchievementAssignment> findByAchievementIdAndGameIdAndUserId(
            AchievementId achievementId,
            GameId gameId,
            UserId userId
    );

    List<AchievementAssignment> findByUserId(UserId userId);

    void deleteByUserId(UserId userId);
}
