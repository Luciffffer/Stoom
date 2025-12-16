package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.infrastructure.client.mappers.String2DArrayBoardMapper;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMoveResponse(
        @JsonProperty("best_move")
        int[][] bestMove,
        @JsonProperty("updated_board")
        String[][] updatedBoard,
        @JsonProperty("current_player")
        String currentPlayer, // "white" or "black"
        @JsonProperty("state_flags")
        StateFlags stateFlags
) {
        public Move getBestMove() {
                return String2DArrayBoardMapper.coordinatesToMove(bestMove);
        }
}
