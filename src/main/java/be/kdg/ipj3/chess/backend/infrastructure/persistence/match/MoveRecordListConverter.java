package be.kdg.ipj3.chess.backend.infrastructure.persistence.match;

import be.kdg.ipj3.chess.backend.domain.match.MoveRecord;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

@Converter
public class MoveRecordListConverter implements AttributeConverter<List<MoveRecord>, String> {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger log = LoggerFactory.getLogger(MoveRecordListConverter.class);

    @Override
    public String convertToDatabaseColumn(List<MoveRecord> moveHistory) {
        if (moveHistory == null || moveHistory.isEmpty()) {
            return "[]";
        }
        try {
            return objectMapper.writeValueAsString(moveHistory);
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to serialize move history", e);
        }
    }

    @Override
    public List<MoveRecord> convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.isBlank()) {
            return new ArrayList<>();
        }
        try {
            log.info("Deserializing move history JSON: {}", dbData);
            JsonNode arrayNode = objectMapper.readTree(dbData);
            List<MoveRecord> result = new ArrayList<>();

            for (JsonNode node: arrayNode) {
                result.add(new MoveRecord(
                        Square.fromString(node.get("from").asText()),
                        Square.fromString(node.get("to").asText()),
                        Piece.PieceType.fromString(node.get("pieceMoved").asText()),
                        Color.valueOf(node.get("colorMoved").asText()),
                        node.get("previousFen").asText(),
                        node.get("capturedPiece").isNull() ? null : Piece.PieceType.fromString(node.get("capturedPiece").asText()),
                        node.get("enPassant").asBoolean(),
                        node.get("castling").asBoolean(),
                        node.get("promotionPiece").isNull() ? null : Piece.PieceType.fromString(node.get("promotionPiece").asText()),
                        node.get("moveNumber").asInt(),
                        node.get("fenSnapshot").asText(),
                        node.get("check").asBoolean(),
                        node.get("checkmate").asBoolean()
                ));
            }

            return result;
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Failed to deserialize move history", e);
        }
    }

}
