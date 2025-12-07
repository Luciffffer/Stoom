package be.kdg.ipj3.chess.backend.domain.exception;

public class ServiceUnavailableException extends RuntimeException {
    public ServiceUnavailableException(String serviceName, Throwable cause) {
        super("Service " + serviceName + " is currently unavailable", cause);
    }
}
