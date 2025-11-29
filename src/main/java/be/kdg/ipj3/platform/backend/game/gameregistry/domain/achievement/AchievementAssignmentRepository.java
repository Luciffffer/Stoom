package be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement;

import be.kdg.ipj3.platform.backend.user.friend.domain.friendship.Friendship;
import be.kdg.ipj3.platform.backend.user.profile.domain.UserId;

import java.util.List;

public interface AchievementAssignmentRepository {
    void save(AchievementAssignment achievementAssignment);
}
