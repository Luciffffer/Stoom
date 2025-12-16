package be.kdg.ipj3.chess.backend.domain.exception;

public class AiBotUnreachableException extends RuntimeException {
    public AiBotUnreachableException(String message) {
        super(message);
    }

    public AiBotUnreachableException(String message, Throwable cause) {
        super(message, cause);
    }
}
