package be.kdg.ipj3.platform.backend.game.order.api;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.game.common.domain.UserId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.order.application.OrderService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/games")
public class GameOwnershipRestController {

    private final OrderService orderService;
    private final AuthenticatedUserProvider authenticatedUserProvider;

    public GameOwnershipRestController(AuthenticatedUserProvider authenticatedUserProvider, OrderService orderService) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.orderService = orderService;
    }

    @GetMapping("/{gameId}/ownership")
    public Map<String, Boolean> doesUserOwnGame(@PathVariable String gameId) {
        final UserId authenticatedUserId = new UserId(authenticatedUserProvider.getUserId());
        boolean owns = orderService.doesUserOwnGame(authenticatedUserId, new GameId(gameId));
        return Map.of("owns", owns);
    }
}
