package be.kdg.ipj3.tictactoe.backend.application.messaging;

import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.tictactoe.backend.application.AiBotService;
import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.SessionId;
import be.kdg.ipj3.tictactoe.backend.infrastructure.messaging.publisher.GameEventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class GameMessageEventHandlerImpl implements GameMessageEventHandler {

    private static final Logger log = LoggerFactory.getLogger(GameMessageEventHandlerImpl.class);
    private final SessionService sessionService;
    private final MatchService matchService;
    private final AiBotService aiBotService;
    private final GameEventPublisher publisher;

    public GameMessageEventHandlerImpl(
            SessionService sessionService,
            MatchService matchService,
            AiBotService aiBotService,
            GameEventPublisher publisher
    ) {
        this.sessionService = sessionService;
        this.matchService = matchService;
        this.aiBotService = aiBotService;
        this.publisher = publisher;
    }

    @Override
    public void handleLobbyStartRequest(
            UUID lobbyId,
            List<User> users,
            List<String> aiPlayers
    ) {
        boolean isAiGame = aiPlayers != null && !aiPlayers.isEmpty();
        String aiDifficulty = isAiGame ? aiPlayers.get(0) : null;

        log.info("Handling lobby start request for lobbyId: {}, isAiGame: {}, aiDifficulty: {}",
                lobbyId, isAiGame, aiDifficulty);

        // Validate AI bot is supported
        if (isAiGame && !aiBotService.isSupported(aiDifficulty)) {
            log.warn("Unsupported AI bot requested: {}", aiDifficulty);
            var message = new GameMatchCreationErrorMessage(
                    lobbyId,
                    "AI bot '" + aiDifficulty + "' is not supported");
            publisher.publishMatchCreationError(message);
            return;
        }

        try {
            // Create sessions
            Map<UserId, SessionId> sessionMap = sessionService.createSessionsWithoutEvent(users, isAiGame);

            // Extract session IDs
            List<SessionId> sessionIds = sessionMap.values().stream().toList();

            // Create match
            var match = matchService.createMatch(
                    sessionIds,
                    isAiGame ? MatchType.AI : MatchType.PVP,
                    aiDifficulty
            );

            var message = new GameMatchCreatedMessage(
                    "tictactoe",
                    lobbyId,
                    match.getId().id()
            );

            publisher.publishMatchCreated(message);
        } catch (Exception e) {
            log.error("Error handling lobby start request for lobbyId {}: {}", lobbyId, e.getMessage(), e);

            var message = new GameMatchCreationErrorMessage(
                    lobbyId,
                    "Failed to create match. Please try again later."
            );

            publisher.publishMatchCreationError(message);
        }
    }

}
