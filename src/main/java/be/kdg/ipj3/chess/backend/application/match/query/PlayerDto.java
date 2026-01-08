package be.kdg.ipj3.chess.backend.application.match.query;

import java.net.URI;

public record PlayerDto(
        String id,
        String displayName,
        URI profilePictureUrl,
        int elo,
        boolean isAi,
        long timeLeftSeconds,
        Integer startingElo,
        Integer eloDelta
) { }
