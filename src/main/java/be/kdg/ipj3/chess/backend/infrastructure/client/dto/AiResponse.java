package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.match.board.Move;

public interface AiResponse {
    Move getBestMove();
}
