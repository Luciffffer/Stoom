package be.kdg.ipj3.platform.backend.game.gameregistry.application.game;

import be.kdg.ipj3.platform.backend.game.api.events.MatchCreatedModuleEvent;
import be.kdg.ipj3.platform.backend.game.api.events.MatchErrorModuleEvent;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.Game;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameId;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.game.GameRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.domain.health.GameHealthRepository;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.GameClient;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.MatchCreationRequest;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.UserDto;
import be.kdg.ipj3.platform.backend.game.gameregistry.infrastructure.client.dto.UserSessionDto;
import be.kdg.ipj3.platform.backend.lobby.api.events.MatchRequestModuleEvent;
import be.kdg.ipj3.platform.backend.user.UserApi;
import feign.FeignException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.UUID;

@Service
public class GameMatchingService {

    private final GameClient gameClient;
    private final GameRepository games;
    private final GameHealthRepository healthRepository;
    private final UserApi userApi;
    private final ApplicationEventPublisher publisher;

    private static final Logger log = LoggerFactory.getLogger(GameMatchingService.class);

    public GameMatchingService(
            GameClient gameClient,
            GameRepository games,
            GameHealthRepository healthRepository,
            ApplicationEventPublisher publisher,
            UserApi userApi
    ) {
        this.gameClient = gameClient;
        this.games = games;
        this.healthRepository = healthRepository;
        this.publisher = publisher;
        this.userApi = userApi;
    }

    @ApplicationModuleListener
    public void onMatchRequested(MatchRequestModuleEvent event) {
        log.info("Processing match request for game {} with {} players",
                event.gameId(), event.playerIds().size());

        var gameId = new GameId(event.gameId());
        var game = games.findById(gameId)
                .orElseThrow(() -> new IllegalArgumentException("Game with id " + event.gameId() + " not found"));

        var users = getUsersForMatch(event.playerIds());
        var sessions = createMatchInGameService(game, users, event.lobbyId());

        publisher.publishEvent(new MatchCreatedModuleEvent(
                event.lobbyId(),
                sessions.stream()
                        .map(session -> new MatchCreatedModuleEvent.UserSessionDto(
                                session.userId(),
                                session.sessionId()
                        ))
                        .toList()
        ));

        log.info("Successfully created match for game {} with {} players",
                event.gameId(), event.playerIds().size());
    }

    private List<UserDto> getUsersForMatch(List<UUID> playerIds) {
        return playerIds.stream()
                .map(userApi::getUserById)
                .map(user -> new UserDto(
                    user.getUserId().id(),
                    user.getUsername()
                ))
                .toList();
    }

    private List<UserSessionDto> createMatchInGameService(Game game, List<UserDto> users, UUID lobbyId) {
        try {
            URI matchCreationUrl = buildMatchCreationUrl(game);
            MatchCreationRequest request = new MatchCreationRequest(true, users);

            return gameClient.createMatch(matchCreationUrl, request);

        } catch (URISyntaxException e) {
            log.error("Invalid game URL for game {}: {}", game.getGameId().value(), game.getBaseUrl());

            sendUnrecoverableErrorEvent(lobbyId, "Invalid game URL configuration for game " + game.getGameId().value());
            throw new IllegalStateException("Invalid game URL configuration", e);

        } catch (FeignException e) {
            log.warn("Game service call failed for game {}: {}",
                    game.getGameId().value(), e.getMessage());
            healthRepository.updateHealthStatus(game.getGameId(), false);
            sendUnrecoverableErrorEvent(lobbyId,
                    "Game service is currently unavailable for game " + game.getGameId().value());
            throw new IllegalStateException(
                    "Failed to create match in game service: " + e.getMessage(), e);

        } catch (Exception e) {
            log.error("Unexpected error while creating match for game {}",
                    game.getGameId().value(), e);
            sendUnrecoverableErrorEvent(lobbyId,
                    "Unexpected error occurred while creating match for game " + game.getGameId().value());
            throw new IllegalStateException(
                    "Unexpected error during match creation", e);
        }
    }

    private URI buildMatchCreationUrl(Game game) throws URISyntaxException {
        String baseUrl = game.getBaseUrl();
        if (!baseUrl.endsWith("/")) {
            baseUrl += "/";
        }
        return new URI(baseUrl + "api/match/create");
    }

    private void sendUnrecoverableErrorEvent(UUID lobbyId, String errorMessage) {
        publisher.publishEvent(new MatchErrorModuleEvent(
                lobbyId,
                errorMessage
        ));
    }

}
