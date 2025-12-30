package be.kdg.ipj3.anticorruptionlayer.domain.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(final String message) {
        super(message);
    }
}