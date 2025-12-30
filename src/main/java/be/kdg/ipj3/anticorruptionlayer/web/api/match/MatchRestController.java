package be.kdg.ipj3.anticorruptionlayer.web.api.match;

import be.kdg.ipj3.anticorruptionlayer.application.match.MatchService;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.web.api.match.dto.GameTicketRequest;
import be.kdg.ipj3.anticorruptionlayer.web.api.match.dto.GameTicketResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchRestController {

    private final MatchService matches;

    public MatchRestController(
            final MatchService matches
    ) {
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