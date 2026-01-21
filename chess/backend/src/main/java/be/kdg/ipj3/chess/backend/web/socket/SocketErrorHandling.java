package be.kdg.ipj3.chess.backend.web.socket;

import be.kdg.ipj3.chess.backend.domain.exception.ForbiddenException;
import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

import java.time.LocalDateTime;

@ControllerAdvice
public class SocketErrorHandling {

    private static final Logger log = LoggerFactory.getLogger(SocketErrorHandling.class);

    @MessageExceptionHandler(NotFoundException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleNotFoundException(NotFoundException ex) {
        log.warn("STOMP - Resource not found: {}", ex.getMessage());
        return new ErrorResponse("NOT_FOUND", ex.getMessage());
    }

    @MessageExceptionHandler(ForbiddenException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleForbiddenException(ForbiddenException ex) {
        log.warn("STOMP - Forbidden: {}", ex.getMessage());
        return new ErrorResponse("FORBIDDEN", ex.getMessage());
    }

    @MessageExceptionHandler(IllegalArgumentException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleIllegalArgumentException(IllegalArgumentException ex) {
        log.warn("STOMP - Invalid argument: {}", ex.getMessage());
        return new ErrorResponse("INVALID_ARGUMENT", ex.getMessage());
    }

    @MessageExceptionHandler(IllegalStateException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleIllegalStateException(IllegalStateException ex) {
        log.warn("STOMP - Invalid state: {}", ex.getMessage());
        return new ErrorResponse("INVALID_STATE", ex.getMessage());
    }

    @MessageExceptionHandler(IllegalMoveException.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleIllegalMoveException(IllegalMoveException ex) {
        log.warn("STOMP - Illegal move: {}", ex.getMessage());
        return new ErrorResponse("ILLEGAL_MOVE", ex.getMessage());
    }

    @MessageExceptionHandler(Exception.class)
    @SendToUser("/queue/errors")
    public ErrorResponse handleGenericException(Exception ex) {
        log.error("STOMP - Unexpected error", ex);
        return new ErrorResponse("INTERNAL_ERROR", "An unexpected error occurred");
    }

    public record ErrorResponse(
            String code,
            String message,
            LocalDateTime timestamp
    ) {
        public ErrorResponse(String code, String message) {
            this(code, message, LocalDateTime.now());
        }
    }
}
