package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.DomainEventPublisher;
import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.game.internalapi.GameApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationView;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.game.GameId;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyType;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.player.PlayerId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class LobbyService {
    private static final Logger log = LoggerFactory.getLogger(LobbyService.class);
    private final LobbyRepository lobbyRepository;
    private final DomainEventPublisher domainEventPublisher;
    private final GameApi gameApi;
    private final ConversationApi conversationApi;

    public LobbyService(LobbyRepository lobbyRepository, DomainEventPublisher domainEventPublisher, GameApi gameApi, ConversationApi conversationApi) {
        this.lobbyRepository = lobbyRepository;
        this.domainEventPublisher = domainEventPublisher;
        this.conversationApi = conversationApi;
        this.gameApi = gameApi;
    }

    public Lobby createLobby(GameId gameId, LobbyType type, PlayerId hostPlayerId) {
        log.debug("Creating lobby for gameId: {}, type: {}, hostPlayerId: {}", gameId, type, hostPlayerId);

        var existingLobby = lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(hostPlayerId, gameId);
        if (existingLobby.isPresent()) {
            log.warn("Player {} is already in a lobby: {}", hostPlayerId, existingLobby.get().getId());
            throw new IllegalStateException("Player is already in a lobby");
        }

        Lobby lobby = Lobby.create(gameId, type, 2, hostPlayerId);
        lobbyRepository.save(lobby);

        log.info("Lobby created with ID: {}", lobby.getId());
        return lobby;
    }

    public Lobby getLobbyByPlayerId(PlayerId playerId) {
        log.debug("Retrieving lobby for playerId: {}", playerId);
        return lobbyRepository.findLobbyByPlayerId(playerId)
                .orElseThrow(() -> {
                    log.warn("No lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player is not in a lobby");
                });
    }

    public Lobby getLastLobbyByPlayerIdAndGameId(PlayerId playerId, GameId gameId) {
        log.debug("Retrieving last lobby for playerId: {}", playerId);
        return lobbyRepository.findLastByPlayerIdAndGameId(playerId, gameId)
                .orElseThrow(() -> {
                    log.warn("No last lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player has no previous lobbies");
                });
    }

    public Lobby getActiveLobby(PlayerId playerId, GameId gameId) {
        log.debug("Retrieving active lobby for playerId: {}", playerId);
        return lobbyRepository.findActiveLobbyByHumanPlayersIdAndGameId(playerId, gameId)
                .orElseThrow(() -> {
                    log.warn("No active lobby found for playerId: {}", playerId);
                    return new NotFoundException("Player is not in an active lobby for the specified game");
                });
    }

    public void leaveLobby(PlayerId playerId) {

        log.debug("Player {} is leaving their lobby", playerId);
        Lobby lobby = getLobbyByPlayerId(playerId);
        lobby.removePlayer(playerId);

        if (lobby.getHumanPlayers().isEmpty()) {
            lobbyRepository.delete(lobby);
            log.info("Lobby {} has been deleted as it has no more players", lobby.getId());
            return;
        }

        lobbyRepository.save(lobby);
        log.info("Player {} has left the lobby {}", playerId, lobby.getId());
    }

    public Lobby requestStart(PlayerId playerId) {
        log.debug("Player {} is starting the game in their lobby", playerId);
        Lobby lobby = getLobbyByPlayerId(playerId);
        lobby.requestStart(playerId);
        lobbyRepository.save(lobby);
        domainEventPublisher.publishEvents(lobby);
        log.info("Game started in lobby {}", lobby.getId());
        return lobby;
    }

    public Lobby addAiPlayer(PlayerId playerId, String aiTypeId) {
        log.debug("Player {} is adding an AI player with type {} to their lobby", playerId, aiTypeId);

        Lobby lobby = getLobbyByPlayerId(playerId);

        // Validate that the aiTypeId exists in the game's supportedAiBots
        String gameId = lobby.getGameId().id();
        if (!gameApi.isValidAiTypeId(gameId, aiTypeId)) {
            log.warn("Invalid AI type ID '{}' for game '{}'", aiTypeId, gameId);
            throw new IllegalArgumentException(
                    "AI type '" + aiTypeId + "' is not supported by game '" + gameId + "'");
        }

        lobby.addAiPlayer(aiTypeId);

        lobbyRepository.save(lobby);
        log.info("AI player with type {} added to lobby {}", aiTypeId, lobby.getId());

        return lobby;
    }

    public Lobby joinLobbyByInviteCode(String inviteCode, PlayerId playerId) {
        log.debug("Player {} is attempting to join lobby with invite code {}", playerId, inviteCode);
        Lobby lobby = lobbyRepository.findLobbyByInviteCode(inviteCode)
                .orElseThrow(() -> {
                    log.warn("No lobby found with invite code: {}", inviteCode);
                    return new NotFoundException("No lobby found with the provided invite code");
                });

        if (lobbyRepository.findLobbyByPlayerId(playerId).isPresent()) {
            log.warn("Player {} is already in a lobby", playerId);
            throw new IllegalStateException("Player is already in a lobby");
        }

        lobby.addPlayer(playerId);
        lobbyRepository.save(lobby);
        log.info("Player {} has joined lobby {}", playerId, lobby.getId());

        return lobby;
    }

    public Lobby updatePlayerReadyStatus(PlayerId playerId, boolean ready) {
        log.debug("Player {} is updating their ready status to {}", playerId, ready);
        Lobby lobby = getLobbyByPlayerId(playerId);
        lobby.updatePlayerReadyStatus(playerId, ready);
        lobbyRepository.save(lobby);
        domainEventPublisher.publishEvents(lobby);
        log.info("Player {} updated their ready status in lobby {}", playerId, lobby.getId());
        return lobby;
    }


    @EventListener
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleGameStartedEvent(LobbyStartedEvent event) {
        log.info("Handling LobbyStartedEvent for lobby ID {}", event.getLobbyId());

        Lobby lobby = lobbyRepository.findById(event.getLobbyId())
                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getLobbyId().id()));

        // Lobbies with 1 human player do not need a conversation
        if(lobby.getHumanPlayers().size() == 1) {
            return;
        }
        List<UUID> userIds = lobby.getHumanPlayers().stream()
                .map(player -> player.getPlayerId().id())
                .collect(Collectors.toList());

        // Create the conversation
        ConversationView conversation = conversationApi.createGroupConversation(userIds);
        lobby.addConversation(conversation.id());
        lobbyRepository.save(lobby);

        log.info("Added conversation ID {} to lobby ID {}", conversation.id(), event.getLobbyId());
    }

}