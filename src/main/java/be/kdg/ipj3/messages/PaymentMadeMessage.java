package be.kdg.ipj3.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Message sent when a user makes a payment (purchases a game).
 * Published to platform.events exchange with routing key "platform.payment"
 * 
 * JSON structure:
 * {
 *   "event_type": "payment.made",
 *   "timestamp": "2025-01-07T14:30:00Z",
 *   "user": {"id": "uuid"},
 *   "game": {"id": "...", "name": "...", "genre": [...]},
 *   "amount": 9.99
 * }
 */
public record PaymentMadeMessage(
        @JsonProperty("event_type") String eventType,
        LocalDateTime timestamp,
        User user,
        Game game,
        double amount
) {
    public record User(
            UUID id
    ) {}

    public record Game(
            String id,
            String name,
            List<String> genre
    ) {}
}

