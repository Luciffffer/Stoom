package be.kdg.ipj3.chess.backend.domain.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;

public record MoveRecord(
        Move move,
        Color colorMoved,
        int moveNumber,
        String fenSnapshot
) {
}
