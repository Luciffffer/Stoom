package be.kdg.ipj3.tictactoe.backend.web.api;


import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.dtos.MatchDto;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import org.springframework.http.ResponseEntity;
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


}
