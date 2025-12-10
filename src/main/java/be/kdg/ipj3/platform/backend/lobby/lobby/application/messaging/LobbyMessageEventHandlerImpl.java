package be.kdg.ipj3.platform.backend.lobby.lobby.application.messaging;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.match.MatchId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.session.SessionId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
@Transactional
public class LobbyMessageEventHandlerImpl implements LobbyMessageEventHandler {

    private static final Logger log = LoggerFactory.getLogger(LobbyMessageEventHandlerImpl.class);
    private final LobbyRepository lobbies;
    private final DomainEventPublisher domainEventPublisher;

    public LobbyMessageEventHandlerImpl(LobbyRepository lobbies, DomainEventPublisher domainEventPublisher) {
        this.lobbies = lobbies;
        this.domainEventPublisher = domainEventPublisher;
    }

    @Override
    public void handleMatchCreated(
            LobbyId lobbyId,
            MatchId matchId
    ) {
        // Find lobby
        var lobbyOpt = lobbies.findById(lobbyId);

        if (lobbyOpt.isEmpty()) {
            log.warn("Lobby with ID {} not found for match creation", lobbyId.id());
            // Do nothing
            return;
        }

        var lobby = lobbyOpt.get();

        // Start lobby
        lobby.start(matchId);
        domainEventPublisher.publishEvents(lobby);

        // Save lobby
        lobbies.save(lobby);
        log.info("Lobby with ID {} started with Match ID {}", lobbyId.id(), matchId);
    }

    @Override
    public void handleMatchCreationError(
            LobbyId lobbyId,
            String errorMessage
    ) {
        // Find lobby
        var lobbyOpt = lobbies.findById(lobbyId);

        if (lobbyOpt.isEmpty()) {
            log.warn("Lobby with ID {} not found for match creation error handling", lobbyId.id());
            // Do nothing
            return;
        }

        var lobby = lobbyOpt.get();

        // Handle error
        lobby.markAsError(errorMessage);

        // Save lobby
        lobbies.save(lobby);
        log.info("Lobby with ID {} handled match creation error: {}", lobbyId.id(), errorMessage);
    }

    @Override
    public void handleMatchFinished(
            MatchId matchId
    ) {
        // Find lobby
        var lobbyOpt = lobbies.findByMatchId(matchId);

        if (lobbyOpt.isEmpty()) {
            log.warn("Lobby with match ID {} not found for match ended handling", matchId.value());
            // Do nothing
            return;
        }

        var lobby = lobbyOpt.get();

        // Mark as finished
        lobby.markAsFinished();

        // Save lobby
        lobbies.save(lobby);
        log.info("Lobby with ID {} marked as finished", lobby.getId().id());
    }

}
