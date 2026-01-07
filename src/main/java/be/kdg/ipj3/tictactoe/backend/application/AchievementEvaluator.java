package be.kdg.ipj3.tictactoe.backend.application;

import be.kdg.ipj3.messages.AchievementUnlockedMessage;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStats;
import be.kdg.ipj3.tictactoe.backend.domain.userstats.UserStatsRepository;
import be.kdg.ipj3.tictactoe.backend.infrastructure.config.commandlinerunners.ServiceRegistration;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher.GameEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Evaluates and publishes achievements based on user game statistics.
 * Sends all applicable achievements after each game - platform handles
 * duplicates.
 */
@Service
public class AchievementEvaluator {
    private static final Logger log = LoggerFactory.getLogger(AchievementEvaluator.class);

    private final UserStatsRepository userStatsRepository;
    private final GameEventPublisher gameEventPublisher;

    // Achievement thresholds
    private static final int[] GAMES_THRESHOLDS = { 1, 5, 20, 50 };
    private static final String[] GAMES_ACHIEVEMENTS = { "first-game", "rookie", "veteran", "expert" };

    private static final int[] WINS_THRESHOLDS = { 1, 5, 20, 50 };
    private static final String[] WINS_ACHIEVEMENTS = { "first-victory", "competitor", "champion",
            "master-of-tic-tac-toe" };

    private static final int[] DRAWS_THRESHOLDS = { 1, 5, 20, 50 };
    private static final String[] DRAWS_ACHIEVEMENTS = { "first-draw", "balancer", "equalizer", "peacekeeper" };

    public AchievementEvaluator(UserStatsRepository userStatsRepository, GameEventPublisher gameEventPublisher) {
        this.userStatsRepository = userStatsRepository;
        this.gameEventPublisher = gameEventPublisher;
    }

    /**
     * Called after a game completes. Updates user stats and publishes all earned
     * achievements.
     * 
     * @param userId The user who completed the game
     * @param result The game result: "win", "lose", "draw", or "abandoned"
     */
    public void evaluateAndPublishAchievements(UserId userId, String result) {
        // Get or create user stats
        UserStats stats = userStatsRepository.findByUserId(userId)
                .orElse(new UserStats(userId));

        // Update stats based on result
        stats.incrementGamesPlayed();
        if ("win".equals(result)) {
            stats.incrementWins();
        } else if ("draw".equals(result)) {
            stats.incrementDraws();
        }
        // "lose" and "abandoned" only increment games played

        userStatsRepository.save(stats);

        // Evaluate and publish all earned achievements
        List<String> earnedAchievements = evaluateAchievements(stats);
        publishAchievements(userId, earnedAchievements);

        log.info("Evaluated achievements for user {}: {} achievements earned", userId.id(), earnedAchievements.size());
    }

    private List<String> evaluateAchievements(UserStats stats) {
        List<String> earned = new ArrayList<>();

        earned.add("feet-lover");

        // Check games played achievements
        for (int i = 0; i < GAMES_THRESHOLDS.length; i++) {
            if (stats.getGamesPlayed() >= GAMES_THRESHOLDS[i]) {
                earned.add(GAMES_ACHIEVEMENTS[i]);
            }
        }

        // Check wins achievements
        for (int i = 0; i < WINS_THRESHOLDS.length; i++) {
            if (stats.getWins() >= WINS_THRESHOLDS[i]) {
                earned.add(WINS_ACHIEVEMENTS[i]);
            }
        }

        // Check draws achievements
        for (int i = 0; i < DRAWS_THRESHOLDS.length; i++) {
            if (stats.getDraws() >= DRAWS_THRESHOLDS[i]) {
                earned.add(DRAWS_ACHIEVEMENTS[i]);
            }
        }

        return earned;
    }

    private void publishAchievements(UserId userId, List<String> achievementIds) {
        String gameId = ServiceRegistration.getGameId();
        LocalDateTime now = LocalDateTime.now();

        for (String achievementId : achievementIds) {
            AchievementUnlockedMessage message = new AchievementUnlockedMessage(
                    achievementId,
                    userId.id(),
                    gameId,
                    now);
            gameEventPublisher.publishAchievementUnlocked(message);
        }
    }
}
