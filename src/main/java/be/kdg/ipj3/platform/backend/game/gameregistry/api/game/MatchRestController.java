package be.kdg.ipj3.platform.backend.game.gameregistry.api.game;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.game.dto.GameTicketDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.game.GameServiceFacade;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/games/{gameId}/matches")
public class MatchRestController {

    private final GameServiceFacade gameServiceFacade;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public MatchRestController(
            final GameServiceFacade gameServiceFacade,
            final AuthenticatedUserProvider authenticatedUserProvider
    ) {
        this.gameServiceFacade = gameServiceFacade;
        this.authenticatedUserProvider = authenticatedUserProvider;
    }

    @GetMapping("/{matchId}/ticket")
    public ResponseEntity<GameTicketDto> getGameTicket(
            @PathVariable String gameId,
            @PathVariable UUID matchId
    ) {
        var userId = authenticatedUserProvider.getUserId();

        var ticket = gameServiceFacade.getGameTicket(
                new GameId(gameId),
                new UserId(userId),
                new MatchId(matchId)
        );

        return ResponseEntity.ok(new GameTicketDto(ticket));
    }

}
