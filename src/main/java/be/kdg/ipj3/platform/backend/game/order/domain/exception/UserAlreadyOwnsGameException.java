package be.kdg.ipj3.platform.backend.game.order.domain.exception;

import be.kdg.ipj3.platform.backend.game.internalapi.GameId;
import be.kdg.ipj3.platform.backend.user.internalapi.UserId;

public class UserAlreadyOwnsGameException extends RuntimeException {

    public UserAlreadyOwnsGameException(UserId useId, GameId gameId){
        super("User " + useId.id() + " already owns game " + gameId.value());
    }
}
