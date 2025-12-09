package be.kdg.ipj3.chess.backend.application.match;

import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import be.kdg.ipj3.chess.backend.domain.exception.NotFoundException;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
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

    public MatchService(
            final MatchRepository matches,
            final GameTicketService tokenService
    ) {
        this.matches = matches;
        this.tokenService = tokenService;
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

}
