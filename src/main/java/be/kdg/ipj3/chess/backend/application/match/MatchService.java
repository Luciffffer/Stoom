package be.kdg.ipj3.chess.backend.application.match;

import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.exception.NotFoundException;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.service.GameStatusEvaluator;
import be.kdg.ipj3.chess.backend.domain.match.service.MoveValidator;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class MatchService {

    private static final Logger log = LoggerFactory.getLogger(MatchService.class);
    private final MatchRepository matches;
    private final GameTicketService tokenService;
    private final MoveValidator moveValidator;
    private final GameStatusEvaluator evaluator;
    private final DomainEventPublisher publisher;

    public MatchService(
            final MatchRepository matches,
            final GameTicketService tokenService,
            final MoveValidator moveValidator,
            final GameStatusEvaluator evaluator,
            final DomainEventPublisher publisher
    ) {
        this.matches = matches;
        this.tokenService = tokenService;
        this.moveValidator = moveValidator;
        this.evaluator = evaluator;
        this.publisher = publisher;
    }

    public String generateGameTicket(MatchId matchId, UserId userId) {
        log.debug("Generating game ticket for matchId: {} and userId: {}", matchId, userId);

        // Ensure match exists
        var match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match not found"));

        // Ensure player is part of the match
        if (!match.hasPlayer(userId)) {
            throw new NotFoundException("Player not found in match");
        }

        return tokenService.createTicket(
                matchId,
                userId,
                match.isOngoing()
                        ? 15 * 60 * 1000  // 15 minutes for ongoing matches
                        : 5 * 60 * 1000  // 5 minutes for viewing match that has ended
        );
    }

    public Match makeMove(
            final Move move,
            final MatchId matchId,
            final UserId userId
    ) {
        var match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match with id " + matchId.value() + " not found"));

        log.info("Match move count before move: {}", match.getMoveNumber());
        match.makeMove(move, userId, moveValidator, evaluator);
        log.info("Match move count after move: {}", match.getMoveNumber());

        matches.save(match);
        publisher.publishEvents(match);
        return match;
    }

    public Match resignMatch(
            final MatchId matchId,
            final UserId userId
    ) {
        var match = matches.findById(matchId)
                .orElseThrow(() -> new NotFoundException("Match with id " + matchId.value() + " not found"));

        match.resign(userId);

        matches.save(match);
        publisher.publishEvents(match);
        return match;
    }

}
