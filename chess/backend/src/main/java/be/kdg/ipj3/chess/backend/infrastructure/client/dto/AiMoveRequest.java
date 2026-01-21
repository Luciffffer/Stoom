package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.FENGenerator;
import be.kdg.ipj3.chess.backend.infrastructure.client.mappers.String2DArrayBoardMapper;
import com.fasterxml.jackson.annotation.JsonProperty;

public record AiMoveRequest(
        @JsonProperty("game_name")
        String gameName,
        String difficulty,
        @JsonProperty("current_player")
        String currentPlayer, // "white" or "black"
        String[][] board,
        @JsonProperty("state_flags")
        StateFlags stateFlags
) {
        public static AiMoveRequest fromDomain(Board board, AiBotId aiBotId) {
                return new AiMoveRequest(
                        "chess",
                        aiBotId.value(),
                        board.getToMove().toString().toLowerCase(),
                        String2DArrayBoardMapper.mapToString2DArray(board),
                        StateFlags.fromDomain(board)
                );
        }
}
