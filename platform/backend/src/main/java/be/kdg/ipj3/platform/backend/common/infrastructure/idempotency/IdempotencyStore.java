package be.kdg.ipj3.platform.backend.common.infrastructure.idempotency;

import java.util.Optional;

public interface IdempotencyStore {
    Optional<String> get(String key);
    void put(String key, String value);
}
