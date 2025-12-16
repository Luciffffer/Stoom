package be.kdg.ipj3.chess.backend.application.messaging;

import be.kdg.ipj3.chess.backend.application.messaging.dto.HumanPlayerDto;
import be.kdg.ipj3.chess.backend.application.user.UserService;
import be.kdg.ipj3.chess.backend.domain.DomainEventPublisher;
import be.kdg.ipj3.chess.backend.domain.aibot.AiBotId;
import be.kdg.ipj3.chess.backend.domain.lobby.LobbyId;
import be.kdg.ipj3.chess.backend.domain.match.Match;
import be.kdg.ipj3.chess.backend.domain.match.MatchId;
import be.kdg.ipj3.chess.backend.domain.match.MatchRepository;
import be.kdg.ipj3.chess.backend.domain.match.player.Player;
import be.kdg.ipj3.chess.backend.infrastructure.messaging.publisher.GameEventPublisher;
import be.kdg.ipj3.messages.GameMatchCreatedMessage;
import be.kdg.ipj3.messages.GameMatchCreationErrorMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Stream;

@Service
@Transactional
public class GameQueueMessageEventHandlerImpl implements GameQueueMessageEventHandler {

    private static final Logger log = LoggerFactory.getLogger(GameQueueMessageEventHandlerImpl.class);
    private final UserService userService;
    private final MatchRepository matches;
    private final GameEventPublisher publisher;
    private final DomainEventPublisher domainEventPublisher;

    public GameQueueMessageEventHandlerImpl(
            final UserService userService,
            final MatchRepository matches,
            final GameEventPublisher publisher,
            final DomainEventPublisher domainEventPublisher
    ) {
        this.userService = userService;
        this.matches = matches;
        this.publisher = publisher;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public void handleLobbyStartRequest(
            final LobbyId lobbyId,
            final List<HumanPlayerDto> users,
            final List<AiBotId> aiBotIds
    ) {
        try {
            // Create users
            var humanPlayerIds = users.stream()
                    .map(hp -> userService.createOrUpdateUser(
                            hp.userId(),
                            hp.displayName(),
                            hp.profilePictureUrl()
                    ).getId())
                    .toList();

            // Check if users are already in an active match
            for (var userId : humanPlayerIds) {
                if (matches.findActiveMatchByUserId(userId).isPresent()) {
                    throw new IllegalStateException("User with id " + userId.value() + " is already in an active match");
                }
            }

            // Create players
            log.debug("Human players: {}", humanPlayerIds);
            var humanPlayers = humanPlayerIds.stream()
                    .map(Player::human)
                    .toList();

            log.debug("AI players: {}", aiBotIds);
            var aiPlayers = aiBotIds.stream()
                    .map(Player::aiBot)
                    .toList();

            var allPlayers = Stream.concat(humanPlayers.stream(), aiPlayers.stream())
                    .toList();

            // Start match
            var match = Match.start(
                    MatchId.create(),
                    allPlayers
            );

            matches.save(match);
            domainEventPublisher.publishEvents(match);

            publisher.publishMatchCreated(
                    new GameMatchCreatedMessage(
                            "blitz-chess",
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
