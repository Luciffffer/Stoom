package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;
import be.kdg.ipj3.chess.backend.infrastructure.client.mappers.String2DArrayBoardMapper;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public record AiMoveResponse(
        @JsonProperty("best_move")
        int[][] bestMove,
        @JsonProperty("updated_board")
        String[][] updatedBoard,
        @JsonProperty("current_player")
        String currentPlayer, // "white" or "black"
        @JsonProperty("state_flags")
        StateFlags stateFlags
) implements AiResponse {
        @Override
        public Move getBestMove() {
                return String2DArrayBoardMapper.coordinatesToMove(bestMove);
        }
}
