package be.kdg.ipj3.platform.backend.game.order.domain.exception;

import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.achievement.AchievementId;

public class UserAlreadyOwnsGameException extends RuntimeException {

    public UserAlreadyOwnsGameException(UserId useId, GameId gameId){
        super("User " + useId.id() + " already owns game " + gameId.value());
    }
}
