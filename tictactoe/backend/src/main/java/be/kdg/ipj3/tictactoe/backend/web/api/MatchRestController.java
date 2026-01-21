package be.kdg.ipj3.tictactoe.backend.web.api;


import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.dtos.MatchDto;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.GameTicketRequest;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.GameTicketResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/matches")
public class MatchRestController {


    private final MatchService matchService;


    public MatchRestController(MatchService matchService) {
        this.matchService = matchService;
    }


    @GetMapping
    public ResponseEntity<MatchDto> getMatchOfSession(@RequestParam UUID sessionId) {
        MatchDto match = matchService.getMatchOfSession(new SessionId(sessionId));
        return ResponseEntity.ok(match);
    }

    @PostMapping("/{matchId}/ticket")
    @PreAuthorize("hasRole('platform')")
    public ResponseEntity<GameTicketResponse> generateGameTicket(
            @PathVariable UUID matchId,
            @RequestBody GameTicketRequest request
    ) {
        var session = matchService.getSessionByUserIdAndMatchId(
                new UserId(request.userId()),
                new MatchId(matchId)
        );

        return ResponseEntity.ok(new GameTicketResponse(
                session.getId().id().toString()
        ));
    }


}
