package be.kdg.ipj3.chess.backend.domain.exception;

public class GameAlreadyEndedException extends RuntimeException {
    public GameAlreadyEndedException(String message) {
        super(message);
    }
}
