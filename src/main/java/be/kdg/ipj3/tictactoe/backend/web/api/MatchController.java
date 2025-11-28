package be.kdg.ipj3.tictactoe.backend.web.api;

import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.MoveRequest;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.ResignRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

import static java.util.UUID.fromString;

@RestController
@RequestMapping("api/match")
public class MatchController {
    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/{matchId}/move")
    public ResponseEntity<?> playMove(@PathVariable("matchId") String matchId,
                                      @RequestBody MoveRequest request) {
        matchService.playMove( new MatchId(fromString(matchId)), new SessionId(fromString(request.sessionId())), request.row(), request.col());
        return ResponseEntity.ok().body(Map.of("status", "ok"));
    }

    @PostMapping("/{matchId}/resign")
    public ResponseEntity<?> resign(@PathVariable("matchId") String matchId,
                                    @RequestBody ResignRequest request) {

        matchService.resign(
                new MatchId(fromString(matchId)),
                new SessionId(fromString(request.sessionId()))
        );

        return ResponseEntity.ok().body(Map.of("status", "resigned"));
    }
}
