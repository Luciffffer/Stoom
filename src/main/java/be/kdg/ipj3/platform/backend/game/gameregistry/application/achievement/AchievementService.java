package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AchievementService {
    private final AchievementAssignmentRepository achievementAssignmentRepository;

    public AchievementService(AchievementAssignmentRepository achievementAssignmentRepository) {
        this.achievementAssignmentRepository = achievementAssignmentRepository;
    }

    public AchievementAssignment AssignAchievement(AchievementId achievementId, GameId gameId, UserId userId, LocalDateTime unlockedAt) {
        AchievementAssignment achievementAssignment = new AchievementAssignment(achievementId, gameId, userId, unlockedAt);
        achievementAssignmentRepository.save(achievementAssignment);
        return achievementAssignment;
    }
}
