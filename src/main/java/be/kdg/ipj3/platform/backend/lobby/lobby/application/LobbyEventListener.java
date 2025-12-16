package be.kdg.ipj3.platform.backend.lobby.lobby.application;

import be.kdg.ipj3.platform.backend.common.domain.exception.NotFoundException;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketMessagePublisher;
import be.kdg.ipj3.platform.backend.common.infrastructure.websockets.WebSocketTopics;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationApi;
import be.kdg.ipj3.platform.backend.communication.internalapi.ConversationView;
import be.kdg.ipj3.platform.backend.lobby.lobby.api.dto.LobbyDto;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.Lobby;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.LobbyRepository;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyMergedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyStartedEvent;
import be.kdg.ipj3.platform.backend.lobby.lobby.domain.lobby.events.LobbyUpdatedEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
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
public class LobbyEventListener {

    private static final Logger log = LogManager.getLogger(LobbyEventListener.class);
    private final LobbyRepository lobbyRepository;
    private final ConversationApi conversationApi;
    private final WebSocketMessagePublisher webSocketMessagePublisher;


    public LobbyEventListener(ConversationApi conversationApi, LobbyRepository lobbyRepository, WebSocketMessagePublisher webSocketMessagePublisher) {
        this.conversationApi = conversationApi;
        this.lobbyRepository = lobbyRepository;
        this.webSocketMessagePublisher = webSocketMessagePublisher;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleLobbyMergedEvent(LobbyMergedEvent event) {
        log.info("Handling LobbyMergedEvent from lobby ID {} to lobby ID {}", event.getFromLobbyId(), event.getTargetLobbyId());
        Lobby targetLobby = lobbyRepository.findById(event.getTargetLobbyId())
                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getTargetLobbyId().id()));

        webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getFromLobbyId().id()), LobbyDto.from(targetLobby));
    }

//    @EventListener
//    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
//    @Transactional(propagation = Propagation.REQUIRES_NEW)
//    public void handleLobbyStartRequestEvent(LobbyStartRequestEvent event) {
//        log.info("Handling LobbyStartRequestEvent for lobby ID {}", event.getLobbyId());
//
//        Lobby lobby = lobbyRepository.findById(event.getLobbyId())
//                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getLobbyId().id()));
//
//        webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getLobbyId().id()), LobbyDto.from(lobby));
//    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleLobbyUpdatedEvent(LobbyUpdatedEvent event) {
        log.info("Handling LobbyUpdatedEvent for lobby ID {}", event.getLobbyId());

        Lobby lobby = lobbyRepository.findById(event.getLobbyId())
                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getLobbyId().id()));

        webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getLobbyId().id()), LobbyDto.from(lobby));
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleGameStartedEvent(LobbyStartedEvent event) {
        log.info("Handling LobbyStartedEvent for lobby ID {}", event.getLobbyId());

        Lobby lobby = lobbyRepository.findById(event.getLobbyId())
                .orElseThrow(() -> new NotFoundException("Lobby not found for ID: " + event.getLobbyId().id()));


        // Lobbies with 1 human player do not need a conversation
        if (lobby.getHumanPlayers().size() == 1) {
            webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getLobbyId().id()), LobbyDto.from(lobby));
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

        webSocketMessagePublisher.publish(WebSocketTopics.lobby(event.getLobbyId().id()), LobbyDto.from(lobby));
        log.info("LOBBY STATE {}", lobby.getStatus());
    }
}
