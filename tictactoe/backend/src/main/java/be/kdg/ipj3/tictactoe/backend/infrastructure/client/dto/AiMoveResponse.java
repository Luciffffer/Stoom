package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMoveResponse(
        @JsonProperty("best_move") int[] bestMove,
        @JsonProperty("updated_board") String[][] updatedBoard
) {
}