package be.kdg.ipj3.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;


public record GamePageVisitMessage(
        @JsonProperty("event_type") String eventType,
        LocalDateTime timestamp,
        User user,
        Game game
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

