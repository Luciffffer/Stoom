package be.kdg.ipj3.tictactoe.backend.web.api;


import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.web.api.match.dtos.MatchDto;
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

        Match match = matchService.getMatchOfSession(new SessionId(sessionId));
        MatchDto dto = MatchDto.from(match);

        return ResponseEntity.ok(dto);
    }


}
