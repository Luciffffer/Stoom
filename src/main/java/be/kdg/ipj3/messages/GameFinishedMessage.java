package be.kdg.ipj3.messages;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record GameFinishedMessage(
        String eventType,
        String matchId,
        LocalDateTime timestamp,
        Game game,
        List<UserResult> userResultList,
        LocalDateTime startTime,
        LocalDateTime endTime

) {
    public record Game(
            String id,
            String gameName,
            List<String> genre
    ) {}

    public record UserResult(
            User user,
            String result

    ) {}

    public record User(
            String id
    ) {}
}