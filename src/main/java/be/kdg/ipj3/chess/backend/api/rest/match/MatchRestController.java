package be.kdg.ipj3.chess.backend.api.rest.match;

import be.kdg.ipj3.chess.backend.api.rest.match.dto.GameTicketRequest;
import be.kdg.ipj3.chess.backend.api.rest.match.dto.GameTicketResponse;
import be.kdg.ipj3.chess.backend.application.auth.GameTicketService;
import be.kdg.ipj3.chess.backend.application.match.MatchService;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.user.UserId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchRestController {

    private final GameTicketService tokenService;
    private final MatchService matches;

    public MatchRestController(
            final GameTicketService tokenService,
            final MatchService matches
    ) {
        this.tokenService = tokenService;
        this.matches = matches;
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

}
