package be.kdg.ipj3.platform.backend.game.order.api;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.AchievementNotInGameException;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.ImageTransferException;
import be.kdg.ipj3.platform.backend.game.order.domain.exception.UserAlreadyOwnsGameException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(name = "OrderErrorHandling")
public class ErrorHandling {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandling.class);

    @ExceptionHandler(UserAlreadyOwnsGameException.class)
    public ResponseEntity<be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse>
    userAlreadyOwnsGameHandler(final UserAlreadyOwnsGameException ex) {

        log.warn("User already owns game: {}", ex.getMessage());

        var errorResponse =
                new be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse(ex.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }
}
