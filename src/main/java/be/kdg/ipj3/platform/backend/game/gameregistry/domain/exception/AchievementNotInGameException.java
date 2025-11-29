package be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;

public class AchievementNotInGameException extends RuntimeException {
    public AchievementNotInGameException(AchievementId achievementId, GameId gameId) {
        super("Game " + gameId.value() + " does not define achievement " + achievementId.value());
    }
}
