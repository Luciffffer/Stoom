package be.kdg.ipj3.tictactoe.backend.web.api.session;


import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.match.Match;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.web.api.match.dtos.MatchDto;
import be.kdg.ipj3.tictactoe.backend.web.api.session.dtos.SessionDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionRestController {


    private final SessionService sessionService;


    public SessionRestController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    @GetMapping("/{id}")
    public ResponseEntity<SessionDto> getSession(@PathVariable final UUID id) {

        Session session = sessionService.getSessionById(new SessionId(id));

        SessionDto dto = SessionDto.from(session);

        return ResponseEntity.ok(dto);
    }


}
