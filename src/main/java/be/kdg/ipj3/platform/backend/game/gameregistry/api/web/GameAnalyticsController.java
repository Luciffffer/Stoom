package be.kdg.ipj3.platform.backend.game.gameregistry.api.web;

import be.kdg.ipj3.platform.backend.common.api.security.AuthenticatedUserProvider;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.api.web.dto.GameViewRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.messaging.publisher.AnalyticsEventPublisher;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/analytics")
public class GameAnalyticsController {

    private final AuthenticatedUserProvider authenticatedUserProvider;
    private final AnalyticsEventPublisher analyticsEventPublisher;

    public GameAnalyticsController(
            AuthenticatedUserProvider authenticatedUserProvider,
            AnalyticsEventPublisher analyticsEventPublisher
    ) {
        this.authenticatedUserProvider = authenticatedUserProvider;
        this.analyticsEventPublisher = analyticsEventPublisher;
    }

    private static final Logger log = LogManager.getLogger(GameAnalyticsController.class);

    @PostMapping("/game-view")
    public void trackGameView(@RequestBody GameViewRequest request) {

        // Get user ID if authenticated
        var userId = Optional.ofNullable(authenticatedUserProvider.getUserIdNullSafe())
                .map(UserId::new)
                .orElse(null);

        GameId gameId = new GameId(request.gameId());

        log.info("Game page visited for {} and user {}", gameId, userId);

        // Publish analytics event
        analyticsEventPublisher.publishGamePageVisit(userId, gameId);
    }
}