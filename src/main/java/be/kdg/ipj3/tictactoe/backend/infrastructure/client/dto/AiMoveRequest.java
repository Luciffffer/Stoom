package be.kdg.ipj3.tictactoe.backend.infrastructure.client.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMoveRequest(
        @JsonProperty("game_name") String gameName,
        String difficulty,
        @JsonProperty("current_player") String currentPlayer,
        String[][] board
) {
}