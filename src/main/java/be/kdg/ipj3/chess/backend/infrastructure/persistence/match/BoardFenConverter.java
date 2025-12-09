package be.kdg.ipj3.chess.backend.infrastructure.persistence.match;

import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.FENParser;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BoardFenConverter implements AttributeConverter<Board, String> {

    @Override
    public String convertToDatabaseColumn(Board board) {
        return board.toFen();
    }

    @Override
    public Board convertToEntityAttribute(String fen) {
        if (fen == null || fen.isBlank()) return null;
        return FENParser.parse(fen);
    }

}
