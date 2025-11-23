package be.kdg.ipj3.platform.backend.user.profile.domain.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(final String message) {
        super(message);
    }
}