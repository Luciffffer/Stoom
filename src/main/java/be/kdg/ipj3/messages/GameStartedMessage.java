package be.kdg.ipj3.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * Message sent when a game match starts.
 * Published to game.events exchange with routing key "game.started"
 * 
 * JSON structure:
 * {
 *   "event_type": "game.started",
 *   "timestamp": "2025-01-07T14:30:00Z",
 *   "match_id": "uuid",
 *   "game": {"id": "...", "name": "...", "genre": [...]},
 *   "users": [{"user": {"id": "uuid"}}, {"user": {"id": "uuid"}}]
 * }
 */
public record GameStartedMessage(
        @JsonProperty("event_type") String eventType,
        @JsonProperty("match_id") UUID matchId,
        LocalDateTime timestamp,
        Game game,
        List<UserWrapper> users
) {
    public record Game(
            String id,
            String name,
            List<String> genre
    ) {}

    public record UserWrapper(
            User user
    ) {}

    public record User(
            UUID id
    ) {}
}

