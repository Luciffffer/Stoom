package be.kdg.ipj3.tictactoe.backend.web.api;

import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchId;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.CreateMatchSessionsRequestDto;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.MoveRequest;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.UserSessionDto;
import be.kdg.ipj3.tictactoe.backend.web.api.dto.ResignRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static java.util.UUID.fromString;

@RestController
@RequestMapping("api/match")
public class MatchController {
    private final MatchService matchService;
    private final SessionService sessionService;

    public MatchController(MatchService matchService, SessionService sessionService) {
        this.matchService = matchService;
        this.sessionService = sessionService;
    }

    @PostMapping("/create")
    public ResponseEntity<List<UserSessionDto>> createSessions(
            @RequestBody CreateMatchSessionsRequestDto request
    ) {
        // Convert DTO → Domain Users
        List<User> users = request.users().stream()
                .map(dto -> new User(
                        new UserId(dto.userId()),
                        dto.username()
                ))
                .toList();

        // Call service
        Map<UserId, SessionId> created = sessionService.createSessions(users, request.isAiGame());

        // Convert map<UserId,SessionId> → List<UserSessionDto>
        List<UserSessionDto> response = created.entrySet().stream()
                .map(e -> new UserSessionDto(
                        e.getKey().id(),
                        e.getValue().id()
                ))
                .toList();

        return ResponseEntity.ok(response);
    }


    @PostMapping("{matchId}/move")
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
