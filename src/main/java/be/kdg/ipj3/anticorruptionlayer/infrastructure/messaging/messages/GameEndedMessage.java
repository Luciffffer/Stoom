package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages;

import java.sql.Timestamp;
import java.util.UUID;

public record GameEndedMessage(
        UUID gameId,
        UUID whitePlayerId,
        UUID blackPlayerId,
        String finalFen,
        EndReason endReason,
        Winner winner,
        int totalMoves,
        String messageType,
        Timestamp timestamp
) {
    public enum Winner {
        WHITE,
        BLACK,
        DRAW
    }

    public enum EndReason {
        CHECKMATE,
        DRAW
    }
}