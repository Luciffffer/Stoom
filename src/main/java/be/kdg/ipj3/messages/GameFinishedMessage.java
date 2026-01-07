package be.kdg.ipj3.messages;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameFinishedMessage(
        @JsonProperty("event_type") String eventType,
        @JsonProperty("match_id") UUID matchId,
        LocalDateTime timestamp,
        Game game,
        List<UserResult> users,
        @JsonProperty("start_time") LocalDateTime startTime,
        @JsonProperty("end_time") LocalDateTime endTime
) {
    public record Game(
            String id,
            String name,
            List<String> genre
    ) {}

    public record UserResult(
            User user,
            String result

    ) {}

    public record User(
            UUID id
    ) {}
}