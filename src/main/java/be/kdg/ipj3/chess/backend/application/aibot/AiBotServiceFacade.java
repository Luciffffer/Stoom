package be.kdg.ipj3.chess.backend.application.aibot;

import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.board.Board;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.infrastructure.client.AiPlayerClient;
import be.kdg.ipj3.chess.backend.infrastructure.client.dto.AiMoveRequest;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class AiBotServiceFacade {

    private static final Logger log = LoggerFactory.getLogger(AiBotServiceFacade.class);
    private final AiPlayerClient aiPlayerClient;

    public AiBotServiceFacade(AiPlayerClient aiPlayerClient) {
        this.aiPlayerClient = aiPlayerClient;
    }

    @Retry(name = "aiPlayerService")
    @CircuitBreaker(name = "aiPlayerService", fallbackMethod = "getBestMoveFallback")
    public Move getBestMove(Board board, AiBotId aiBotId) {
        log.info("Requesting best move from AI Player service for bot ID: {}", aiBotId.value());
        var request = AiMoveRequest.fromDomain(board, aiBotId);
        var response = aiPlayerClient.getBestMove(request);
        return response.getBestMove();
    }

    // Fallbacks

    public Move getBestMoveFallback(Board match, AiBotId aiBotId, Throwable t) {
        log.error("AI Player service is unavailable. Executing fallback for bot ID: {}", aiBotId.value(), t);
        throw new ServiceUnavailableException("AI Player Service", t);
    }

}
