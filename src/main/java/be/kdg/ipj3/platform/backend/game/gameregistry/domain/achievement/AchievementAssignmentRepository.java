package be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;

import java.util.List;
import java.util.Optional;

public interface AchievementAssignmentRepository {
    void save(AchievementAssignment achievementAssignment);

    Optional<AchievementAssignment> findByAchievementIdAndGameIdAndUserId(
            AchievementId achievementId,
            GameId gameId,
            UserId userId
    );
}
