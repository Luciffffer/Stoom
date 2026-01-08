package be.kdg.ipj3.chess.backend.web.api.match;

import be.kdg.ipj3.chess.backend.application.match.MatchQueryService;
import be.kdg.ipj3.chess.backend.web.api.match.dto.GameTicketRequest;
import be.kdg.ipj3.chess.backend.web.api.match.dto.GameTicketResponse;
import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import be.kdg.ipj3.chess.backend.application.match.MatchService;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import be.kdg.ipj3.chess.backend.web.api.match.dto.MatchReviewResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchRestController {

    private final GameTicketService tokenService;
    private final MatchService matches;
    private final MatchQueryService matchQueryService;

    public MatchRestController(
            final GameTicketService tokenService,
            final MatchService matches,
            final MatchQueryService matchQueryService
    ) {
        this.tokenService = tokenService;
        this.matches = matches;
        this.matchQueryService = matchQueryService;
    }

    @PostMapping("/{matchId}/ticket")
    @PreAuthorize("hasRole('platform')")
    public ResponseEntity<GameTicketResponse> generateGameTicket(
            @PathVariable UUID matchId,
            @RequestBody GameTicketRequest request
    ) {
        var ticket = matches.generateGameTicket(
                new MatchId(matchId),
                new UserId(request.userId())
        );

        return ResponseEntity.ok(new GameTicketResponse(
                ticket
        ));
    }

    @GetMapping("/review")
    public ResponseEntity<MatchReviewResponse> getMatchReview(
            @RequestParam String ticket
    ) {
        var tokenClaims = tokenService.validate(ticket);

        var review = matchQueryService.getMatchReview(
                tokenClaims.matchId(),
                tokenClaims.userId()
        );

        return ResponseEntity.ok(MatchReviewResponse.fromQueryDto(review));
    }

}
