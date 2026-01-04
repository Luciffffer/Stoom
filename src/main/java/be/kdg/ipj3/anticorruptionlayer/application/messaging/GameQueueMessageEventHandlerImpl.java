package be.kdg.ipj3.anticorruptionlayer.application.messaging;

import be.kdg.ipj3.anticorruptionlayer.domain.DomainEventPublisher;
import be.kdg.ipj3.anticorruptionlayer.domain.lobby.LobbyId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.Match;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchId;
import be.kdg.ipj3.anticorruptionlayer.domain.match.MatchRepository;
import be.kdg.ipj3.anticorruptionlayer.domain.match.UserId;
import be.kdg.ipj3.anticorruptionlayer.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GameQueueMessageEventHandlerImpl implements GameQueueMessageEventHandler {

    private static final Logger log = LoggerFactory.getLogger(GameQueueMessageEventHandlerImpl.class);
    private final MatchRepository matches;
    private final GameEventPublisher publisher;
    private final DomainEventPublisher domainEventPublisher;

    @Value("${service.platform.registration.gameId}")
    private String gameId;

    public GameQueueMessageEventHandlerImpl(
            final MatchRepository matches,
            final GameEventPublisher publisher,
            final DomainEventPublisher domainEventPublisher
    ) {
        this.matches = matches;
        this.publisher = publisher;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public void handleLobbyStartRequest(
            final LobbyId lobbyId,
            final List<UserId> users) {
        try {

            // Check if users are already in an active match
            for (var userId : users) {
                if (matches.findActiveMatchByUserId(userId).isPresent()) {
                    throw new IllegalStateException("User with id " + userId.value() + " is already in an active match");
                }
            }

            // Start match
            var match = Match.start(
                    MatchId.create(),
                    users
            );

            matches.save(match);
            domainEventPublisher.publishEvents(match);

            //ToDo: why are we publishing the event here again?
            publisher.publishMatchCreated(
                    new GameMatchCreatedMessage(
                            gameId,
                            lobbyId.value(),
                            match.getId().value()
                    )
            );
        } catch (Exception e) {
            log.error("Error while handling lobby start request for lobbyId {}: {}", lobbyId.value(), e.getMessage(), e);

            var message = new GameMatchCreationErrorMessage(
                    lobbyId.value(),
                    "Failed to create match: " + e.getMessage()
            );

            publisher.publishMatchCreationError(message);
        }
    }

}
