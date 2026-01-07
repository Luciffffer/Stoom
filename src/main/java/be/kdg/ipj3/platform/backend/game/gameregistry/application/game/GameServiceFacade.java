package be.kdg.ipj3.platform.backend.game.gameregistry.application.game;

import be.kdg.ipj3.platform.backend.common.domain.exception.ForbiddenException;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.domain.exception.ServiceUnavailableException;
import be.kdg.ipj3.platform.backend.common.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.game.gameregistry.application.health.GameHealthCheckService;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.api.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.GameClient;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.GameTicketDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.GameTicketRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.LeaderboardDto;
import be.kdg.ipj3.platform.backend.game.order.application.OrderService;
import be.kdg.ipj3.platform.backend.user.api.UserId;
import feign.FeignException;
import feign.RetryableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.ConnectException;
import java.net.URI;

@Service
@Transactional
public class GameServiceFacade {

    private static final Logger log = LoggerFactory.getLogger(GameServiceFacade.class);
    private final GameRepository games;
    private final GameClient gameClient;
    private final OrderService orders;
    private final GameHealthCheckService healthChecks;

    public GameServiceFacade(
            final GameRepository games,
            final GameClient gameClient,
            final OrderService orders,
            final GameHealthCheckService healthChecks
    ) {
        this.games = games;
        this.gameClient = gameClient;
        this.orders = orders;
        this.healthChecks = healthChecks;
    }

    // --- Game Ticket Retrieval ---

    public String getGameTicket(
            final GameId gameId,
            final UserId userId,
            final MatchId matchId
    ) {
        // Retrieve game to verify existence
        var game = games.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game with id " + gameId.value() + " not found"));

        // Verify user owns the game
        if (!orders.doesUserOwnGame(userId, gameId)) {
            log.warn("User {} does not own game {}", userId.id(), gameId.value());
            throw new ForbiddenException("User does not own the game");
        }

        // Request ticket from game service
        return requestTicketFromGameService(game, userId, matchId);
    }

    private String requestTicketFromGameService(
            final Game game,
            final UserId userId,
            final MatchId matchId
    ) {
        try {
            URI ticketUri = URI.create(game.getBaseUrl() + "/api/matches/" + matchId.value() + "/ticket");
            GameTicketDto ticket = gameClient.getMatchTicket(ticketUri, new GameTicketRequest(userId.id()));
            return ticket.ticket();

        } catch (FeignException.NotFound e) {
            // Pass through 404 with original body
            throw new NotFoundException(e.contentUTF8());

        } catch (FeignException e) {
            if (e.status() >= 500) {
                logAndThrowServiceUnavailable(game.getGameInformation().title(), e);
            }
            throw e;
        }
    }

    // --- Leaderboard Retrieval ---

    public LeaderboardDto getGameLeaderboard(
            final GameId gameId,
            final UserId userId,
            final long amount,
            final long offset
    ) {
        var game = games.findById(gameId)
                .orElseThrow(() -> new NotFoundException("Game with id " + gameId.value() + " not found"));

        try {
            URI leaderboardUri = URI.create(game.getBaseUrl() + "/api/users/leaderboard");

            if (amount > 0) {
                leaderboardUri = URI.create(leaderboardUri + "?limit=" + amount);
            }

            if (offset > 0) {
                String separator = amount > 0 ? "&" : "?";
                leaderboardUri = URI.create(leaderboardUri + separator + "offset=" + offset);
            }

            if (userId != null) {
                String separator = (amount > 0 || offset > 0) ? "&" : "?";
                leaderboardUri = URI.create(leaderboardUri + separator + "userId=" + userId.id());
            }

            return gameClient.getLeaderboard(leaderboardUri);

        } catch (FeignException.NotFound e) {
            // Pass through
            throw new NotFoundException(e.contentUTF8());

        } catch (FeignException e) {
            logAndThrowServiceUnavailable(game.getGameInformation().title(), e);
            return null; // Unreachable
        }
    }

    // --- Helpers ---

    private void logAndThrowServiceUnavailable(String gameTitle, FeignException e) {
        log.error("Game service {} is unavailable: {}", gameTitle, e.status());
        healthChecks.updateGameHealthStatus(new GameId(gameTitle), false);
        throw new ServiceUnavailableException(gameTitle, e);
    }

}
