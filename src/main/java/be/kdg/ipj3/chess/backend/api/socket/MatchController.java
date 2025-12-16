package be.kdg.ipj3.chess.backend.api.socket;

import be.kdg.ipj3.chess.backend.api.socket.dto.JoinResponse;
import be.kdg.ipj3.chess.backend.api.socket.dto.MatchStateDto;
import be.kdg.ipj3.chess.backend.api.socket.dto.MoveRequest;
import be.kdg.ipj3.chess.backend.application.match.MatchQueryService;
import be.kdg.ipj3.chess.backend.application.match.MatchService;
import be.kdg.ipj3.chess.backend.domain.exception.ForbiddenException;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.board.Color;
import be.kdg.ipj3.chess.backend.domain.match.board.Move;
import be.kdg.ipj3.chess.backend.domain.match.board.Piece;
import be.kdg.ipj3.chess.backend.domain.match.board.Square;
import be.kdg.ipj3.chess.backend.infrastructure.config.websocket.MatchPrincipal;
import be.kdg.ipj3.chess.backend.infrastructure.websocket.WebSocketMessagePublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.util.UUID;

@Controller
public class MatchController {

    private static final Logger log = LoggerFactory.getLogger(MatchController.class);
    private final MatchService matches;
    private final MatchQueryService matchQueryService;

    public MatchController(
            final MatchService matches,
            final MatchQueryService matchQueryService
    ) {
        this.matches = matches;
        this.matchQueryService = matchQueryService;
    }

    @MessageMapping("/match.{matchId}.move")
    public void makeMove(
            @DestinationVariable UUID matchId,
            @Payload MoveRequest moveRequest,
            Principal principal
    ) {
        log.info("Received move request from {} to {}", principal.getName(), matchId);
        MatchPrincipal matchPrincipal = (MatchPrincipal) principal;

        // Ensure the ticket's matchId matches the destination matchId
        if (!matchPrincipal.matchId().equals(new MatchId(matchId))) {
            throw new ForbiddenException("Match ID in ticket does not match destination");
        }

        matches.makeMove(
                new Move(
                        Square.fromString(moveRequest.from()),
                        Square.fromString(moveRequest.to()),
                        Piece.PieceType.fromString(moveRequest.promotion())
                ),
                matchPrincipal.matchId(),
                matchPrincipal.userId()
        );
    }

    @MessageMapping("/match.{matchId}.resign")
    public void resignMatch(
            @DestinationVariable UUID matchId,
            Principal principal
    ) {
        log.info("Received resign request from {} to {}", principal.getName(), matchId);
        MatchPrincipal matchPrincipal = (MatchPrincipal) principal;

        // Ensure the ticket's matchId matches the destination matchId
        if (!matchPrincipal.matchId().equals(new MatchId(matchId))) {
            throw new ForbiddenException("Match ID in ticket does not match destination");
        }

        matches.resignMatch(
                matchPrincipal.matchId(),
                matchPrincipal.userId()
        );
    }

    @MessageMapping("/match.join")
    @SendToUser("/queue/match.join")
    public JoinResponse joinMatch(
            Principal principal
    ) {
        log.info("User {} is joining a match", principal.getName());
        MatchPrincipal matchPrincipal = (MatchPrincipal) principal;

        var matchState = matchQueryService.getMatchState(matchPrincipal.matchId());
        return new JoinResponse(
                MatchStateDto.fromView(matchState),
                matchState.whitePlayer().id().equals(matchPrincipal.userId().value().toString())
                    ? Color.WHITE : Color.BLACK
        );
    }

    @MessageMapping("/match.{matchId}.sync")
    @SendToUser("/queue/match.state")
    public MatchStateDto synctimer(
            @DestinationVariable UUID matchId,
            Principal principal
    ) {
        log.info("Received timer sync request from {} to {}", principal.getName(), matchId);
        MatchPrincipal matchPrincipal = (MatchPrincipal) principal;

        // Ensure the ticket's matchId matches the destination matchId
        if (!matchPrincipal.matchId().equals(new MatchId(matchId))) {
            throw new ForbiddenException("Match ID in ticket does not match destination");
        }

        var matchState = matchQueryService.getMatchState(matchPrincipal.matchId());
        return MatchStateDto.fromView(matchState);
    }

}
