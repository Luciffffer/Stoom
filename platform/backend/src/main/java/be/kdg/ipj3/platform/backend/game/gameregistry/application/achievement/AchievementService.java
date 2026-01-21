package be.kdg.ipj3.platform.backend.game.gameregistry.application.achievement;

import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameRegistryService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignment;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.achievement.AchievementAssignmentRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.AchievementNotInGameException;
import be.kdg.ipj3.platform.backend.game.api.events.AchievementAssignedEvent;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.Achievement;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;
import be.kdg.ipj3.platform.backend.user.api.UserApi;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import be.kdg.ipj3.platform.backend.user.api.events.AddTokensToUserEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Transactional
@Service
public class AchievementService {
    private static final Logger log = LogManager.getLogger(AchievementService.class);
    private final AchievementAssignmentRepository achievementAssignmentRepository;
    private final UserApi userApi;
    private final GameRegistryService gameRegistryService;
    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${tokens.achievement-reward:100}")
    private int rewardTokens;


    public AchievementService(AchievementAssignmentRepository achievementAssignmentRepository, UserApi userApi, GameRegistryService gameRegistryService, ApplicationEventPublisher applicationEventPublisher) {
        this.achievementAssignmentRepository = achievementAssignmentRepository;
        this.userApi = userApi;
        this.gameRegistryService = gameRegistryService;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public AchievementAssignment assignAchievement(AchievementId achievementId, GameId gameId, UserId userId, LocalDateTime unlockedAt) {
        // check if user exists, will throw exception if not
        userApi.getUserById(userId.id());

        // check if game exists and has the achievement
        Game game = gameRegistryService.getById(gameId);
        Achievement achievement = game.getAchievements().stream()
                .filter(a -> a.id().equals(achievementId))
                .findFirst()
                .orElseThrow(() -> new AchievementNotInGameException(achievementId, gameId));

        // Check if assignment already exists
        var existingAssignment = achievementAssignmentRepository.findByAchievementIdAndGameIdAndUserId(achievementId, gameId, userId);

        if (existingAssignment.isPresent()) {
            // Return the existing assignment instead of creating a duplicate
            log.info("Achievement with id {}, user {} already exists", achievementId.value(), userId.id());
            return existingAssignment.get();
        }

        AchievementAssignment achievementAssignment = new AchievementAssignment(achievementId, gameId, userId, unlockedAt);
        log.info("Assigning achievement with id {} to user with id {}", achievementId.value(), userId.id());

        // Publish event
        applicationEventPublisher.publishEvent(
                new AddTokensToUserEvent(userId, rewardTokens)
        );


        achievementAssignmentRepository.save(achievementAssignment);

        // Publish notification event
        applicationEventPublisher.publishEvent(new AchievementAssignedEvent(
                userId.id(),
                achievementId.value(),
                achievement.name(),
                gameId.value(),
                rewardTokens));

        return achievementAssignment;
    }

    public List<UserAchievementDto> getAchievementAssignmentsOfUser(UserId userId) {
        List<AchievementAssignment> assignments = achievementAssignmentRepository.findByUserId(userId);

        return assignments.stream()
                .map(assignment -> {
                    Game game = gameRegistryService.getById(assignment.getGameId());
                    Achievement achievement = game.getAchievements().stream()
                            .filter(a -> a.id().equals(assignment.getAchievementId()))
                            .findFirst()
                            .orElseThrow(() -> new IllegalStateException(
                                    "Achievement not found for assignment: " + assignment.getAchievementId().value()));
                    return UserAchievementDto.from(assignment, achievement);
                })
                .toList();
    }
}
