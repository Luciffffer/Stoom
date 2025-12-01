package be.kdg.ipj3.platform.backend.game.gameregistry.api;

import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.AchievementNotInGameException;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.exception.ImageTransferException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice(name = "RegistryErrorHandling")
public class ErrorHandling {

    private static final Logger log = LoggerFactory.getLogger(ErrorHandling.class);

    @ExceptionHandler(ImageTransferException.class)
    public ResponseEntity<be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse> imageTransferHandler(final ImageTransferException ex) {
        log.warn("Image transfer exception: {}", ex.getMessage());
        var errorResponse = new be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(errorResponse);
    }

    @ExceptionHandler(AchievementNotInGameException.class)
    public ResponseEntity<be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse> achievementNotInGameHandler(final AchievementNotInGameException ex) {
        log.warn("Achievement not in game exception: {}", ex.getMessage());
        var errorResponse = new be.kdg.ipj3.platform.backend.common.api.ErrorHandling.ErrorResponse(ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }



}
