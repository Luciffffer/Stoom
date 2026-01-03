package be.kdg.ipj3.chess.backend.infrastructure.client.dto;

import be.kdg.ipj3.chess.backend.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public record StockfishResponse(
        @JsonProperty("from")
        String from,
        @JsonProperty("to")
        String to,
        String type,
        String text
) implements AiResponse {
    private static final Logger log = LoggerFactory.getLogger(StockfishResponse.class);

    @Override
    public Move getBestMove() {
        log.debug("StockfishResponseDto - from: {}, to: {}", from, to);

        if (Objects.equals(type, "error")) {
            log.error("Stockfish returned error: {}", text);
            throw new ServiceUnavailableException("Stockfish Service", new Throwable("Stockfish returned error"));
        }

        return new Move(
                Square.fromString(from),
                Square.fromString(to)
        );
    }
}
