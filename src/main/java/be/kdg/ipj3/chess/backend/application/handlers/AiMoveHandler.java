package be.kdg.ipj3.chess.backend.application.handlers;

import be.kdg.ipj3.chess.backend.application.aibot.AiBotServiceFacade;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.exception.AiBotUnreachableException;
import be.kdg.ipj3.chess.backend.domain.exception.IllegalMoveException;
import be.kdg.ipj3.chess.backend.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.events.MatchStartedEvent;
import be.kdg.ipj3.chess.backend.domain.match.events.MoveMadeEvent;
import be.kdg.ipj3.chess.backend.domain.match.service.GameStatusEvaluator;
import be.kdg.ipj3.chess.backend.domain.match.service.MoveValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class AiMoveHandler {

    private static final Logger log = LoggerFactory.getLogger(AiMoveHandler.class);
    private static final int MAX_RETRY_ATTEMPTS = 3;
    private static final long HUMAN_LIKE_DELAY_MS = 300;

    private final MatchRepository matches;
    private final AiBotServiceFacade aiServiceFacade;
    private final DomainEventPublisher publisher;
    private final MoveValidator moveValidator;
    private final GameStatusEvaluator evaluator;

    public AiMoveHandler(
            final MatchRepository matches,
            final AiBotServiceFacade aiServiceFacade,
            final DomainEventPublisher publisher,
            final MoveValidator moveValidator,
            final GameStatusEvaluator evaluator
    ) {
        this.matches = matches;
        this.aiServiceFacade = aiServiceFacade;
        this.publisher = publisher;
        this.moveValidator = moveValidator;
        this.evaluator = evaluator;
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMoveMade(MoveMadeEvent event) {
        handleAiMove(event.getMatchId());
    }

    @Async
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onMatchStarted(MatchStartedEvent event) {
        handleAiMove(event.getMatchId());
    }

    private void handleAiMove(MatchId matchId) {
        simulateHumanDelay();

        var match = loadMatch(matchId);
        if (match == null || !shouldProcessAiMove(match)) {
            return;
        }

        try {
            processAiMove(match);
        } catch (AiBotUnreachableException e) {
            log.error("Failed to process AI move for match {}: {}", matchId, e.getMessage());
            match.abort(); // Abort the match if AI is unreachable
        }
        saveAndPublish(match);
    }

    private void simulateHumanDelay() {
        try {
            Thread.sleep(HUMAN_LIKE_DELAY_MS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private Match loadMatch(MatchId matchId) {
        return matches.findById(matchId)
                .orElseGet(() -> {
                    log.warn("Match with ID {} not found for AI move handling", matchId);
                    return null;
                });
    }

    private boolean shouldProcessAiMove(Match match) {
        if (!match.isOngoing()) {
            log.debug("Match {} is not ongoing, skipping AI move", match.getId());
            return false;
        }

        var player = match.getNextToMovePlayer();
        if (player.isHuman()) {
            log.debug("Next player is human for match {}, skipping AI move", match.getId());
            return false;
        }

        return true;
    }

    private void processAiMove(Match match) {
        log.debug("AI is calculating move for match ID: {}", match.getId());

        var player = match.getNextToMovePlayer();
        Move aiMove = requestAiMove(match, player.getAiBotId());

        log.info("AI move for match ID {}: {}", match.getId(), aiMove);

        applyAiMoveWithRetry(match, aiMove);
    }

    private Move requestAiMove(Match match, AiBotId aiBotId) {
        try {
            return aiServiceFacade.getBestMove(match.getBoard(), aiBotId);
        } catch (ServiceUnavailableException e) {
            log.error("AI service unreachable for match {}", match.getId(), e);
            throw new AiBotUnreachableException("AI service is currently unavailable", e);
        }
    }

    private void applyAiMoveWithRetry(Match match, Move aiMove) {
        for (int attempt = 1; true; attempt++) {
            try {
                match.makeAiMove(aiMove, moveValidator, evaluator);
                return;
            } catch (IllegalMoveException e) {
                log.warn("Attempt {}/{}: Illegal AI move '{}' for match {}: {}",
                        attempt, MAX_RETRY_ATTEMPTS, aiMove, match.getId(), e.getMessage());

                if (attempt == MAX_RETRY_ATTEMPTS) {
                    log.error("Max retries reached. AI made illegal move for match {}", match.getId());
                    throw new AiBotUnreachableException("AI made illegal moves repeatedly", e);
                }

                // Retry with a new move
                var player = match.getNextToMovePlayer();
                aiMove = requestAiMove(match, player.getAiBotId());
            }
        }
    }

    private void saveAndPublish(Match match) {
        publisher.publishEvents(match);
        matches.save(match);
    }

}
