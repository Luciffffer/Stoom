package be.kdg.ipj3.platform.backend.common.infrastructure.exception;

public class IdentityProviderException extends RuntimeException {
    public IdentityProviderException(String message) {
        super(message);
    }

    public IdentityProviderException(String message, Throwable cause) {
        super(message, cause);
    }
}
