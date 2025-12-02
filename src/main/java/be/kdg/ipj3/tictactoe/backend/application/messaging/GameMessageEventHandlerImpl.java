package be.kdg.ipj3.tictactoe.backend.application.messaging;

import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import be.kdg.ipj3.tictactoe.backend.application.MatchService;
import be.kdg.ipj3.tictactoe.backend.application.SessionService;
import be.kdg.ipj3.tictactoe.backend.domain.User;
import be.kdg.ipj3.tictactoe.backend.domain.UserId;
import be.kdg.ipj3.tictactoe.backend.domain.match.MatchType;
import be.kdg.ipj3.tictactoe.backend.domain.session.Session;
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
    private final GameEventPublisher publisher;

    public GameMessageEventHandlerImpl(
            SessionService sessionService,
            MatchService matchService,
            GameEventPublisher publisher
    ) {
        this.sessionService = sessionService;
        this.matchService = matchService;
        this.publisher = publisher;
    }

    @Override
    public void handleLobbyStartRequest(
            UUID lobbyId,
            List<User> users,
            boolean isAiGame
    ) {
        try {
            // Create sessions
            Map<UserId, SessionId> sessionMap = sessionService.createSessionsWithoutEvent(users, isAiGame);

            // Extract session IDs
            List<SessionId> sessionIds = sessionMap.values().stream().toList();

            // Create match
            var match = matchService.createMatch(
                    sessionIds,
                    isAiGame ? MatchType.AI : MatchType.PVP
            );

            var message = new GameMatchCreatedMessage(
                    "tictactoe",
                    lobbyId,
                    match.getId().id(),
                    sessionMap.entrySet().stream()
                            .map(e -> new GameMatchCreatedMessage.UserSessionDto(
                                    e.getKey().id(),
                                    e.getValue().id()
                            )).toList()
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
