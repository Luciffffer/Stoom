package be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.messages;

import be.kdg.ipj3.anticorruptionlayer.domain.match.Color;

import java.sql.Timestamp;
import java.util.UUID;

public record MoveMadeMessage(
        UUID gameId,
        String fromSquare,
        String toSquare,
        String sanNotation,
        String fenAfterMove,
        Color player,
        int moveNumber,
        UUID whitePlayerId,
        UUID blackPlayerId,
        Timestamp timestamp
) {
}