package be.kdg.ipj3.chess.backend.api.socket.dto;

import be.kdg.ipj3.chess.backend.domain.match.board.Color;

public record JoinResponse(
        MatchStateDto matchState,
        Color yourColor
) {
}
